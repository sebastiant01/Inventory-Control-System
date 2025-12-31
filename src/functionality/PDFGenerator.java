package functionality;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import classes.*;

/**
 * Utility class responsible for generating PDF reports.
 * <p>
 * This class creates different types of PDF documents using Apache PDFBox,
 * such as inventory reports, sales reports, and full inventory listings.
 * <p>
 * All generated files are saved automatically in the user's Downloads
 * directory (or an OS-equivalent alternative).
 *
 * @author Sebastian T.
 * @version 1.0
 * @since 2025-12-28
 */
public class PDFGenerator {

    /**
     * Generates an inventory summary report in PDF format.
     * <p>
     * The report includes product names, codes, available units,
     * minimum thresholds, total units, and stock warnings.
     *
     * @param inventory list of products currently in the inventory
     * @throws IOException if an error occurs while creating or saving the PDF file
     */
    public static void generateInventoryReportPDF(ArrayList<Product> inventory) {
        String fileName = getDirectoryPath() + generateFileName("Inventory_Report");

        try {
            PDDocument document = new PDDocument();
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            PDPageContentStream cs = new PDPageContentStream(document, page);

            float y = 750;
            float margin = 50;

            // Title
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 18);
            cs.beginText();
            cs.newLineAtOffset(margin, y);
            cs.showText("INVENTORY REPORT");
            cs.endText();
            y -= 25;

            // Date
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
            cs.beginText();
            cs.newLineAtOffset(margin, y);
            cs.showText("Date: " + LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
            cs.endText();
            y -= 30;

            // Headers
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 9);
            cs.beginText();
            cs.newLineAtOffset(margin, y);
            cs.showText("Product Name");
            cs.newLineAtOffset(180, 0);
            cs.showText("Code");
            cs.newLineAtOffset(130, 0);
            cs.showText("Units");
            cs.newLineAtOffset(70, 0);
            cs.showText("Threshold");
            cs.endText();
            y -= 15;

            // Separator
            cs.moveTo(margin, y);
            cs.lineTo(545, y);
            cs.stroke();
            y -= 15;

            // Data
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 9);
            int total = 0;

            for (Product product : inventory) {
                if (y < 80) {
                    cs.close();
                    page = new PDPage(PDRectangle.A4);
                    document.addPage(page);
                    cs = new PDPageContentStream(document, page);
                    y = 750;
                }

                cs.beginText();
                cs.newLineAtOffset(margin, y);
                cs.showText(truncate(product.getProductName(), 28));
                cs.newLineAtOffset(180, 0);
                cs.showText(product.getCode());
                cs.newLineAtOffset(130, 0);
                cs.showText(String.valueOf(product.getAvailableUnits()));
                cs.newLineAtOffset(70, 0);
                cs.showText(String.valueOf(product.getMinimumThreshold()));
                cs.endText();

                total += product.getAvailableUnits();
                y -= 13;
            }

            y -= 10;
            cs.moveTo(margin, y);
            cs.lineTo(545, y);
            cs.stroke();
            y -= 20;

            // Total products
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 10);
            cs.beginText();
            cs.newLineAtOffset(margin, y);
            cs.showText("Total products: " + total);
            cs.endText();
            y -= 25;

            // Warnings
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 11);
            cs.beginText();
            cs.newLineAtOffset(margin, y);
            cs.showText("WARNINGS:");
            cs.endText();
            y -= 18;

            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 9);
            for (Product product : inventory) {
                if (y < 50) break;

                if (product.getAvailableUnits() == 0) {
                    cs.beginText();
                    cs.newLineAtOffset(margin, y);
                    cs.showText("* " + truncate(product.getProductName(), 30) + " has 0 units");
                    cs.endText();
                    y -= 13;
                } else if (product.getAvailableUnits() <= product.getMinimumThreshold()) {
                    cs.beginText();
                    cs.newLineAtOffset(margin, y);
                    cs.showText("* " + truncate(product.getProductName(), 30)
                            + " is low (" + product.getAvailableUnits() + " units)");
                    cs.endText();
                    y -= 13;
                }
            }

            cs.close();
            document.save(fileName);
            document.close();

            System.out.println("✓ PDF saved: " + fileName);
            System.out.println();

        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    /**
     * Generates a sales report PDF.
     * <p>
     * The report includes total profits grouped by product
     * and a final total profit amount.
     *
     * @param totalSales list of registered sales
     * @throws IOException if an error occurs while creating or saving the PDF file
     */
    public static void generateSalesReportPDF(ArrayList<Sale> totalSales) {
        String fileName = getDirectoryPath() + generateFileName("Sales_Report");

        try {
            PDDocument document = new PDDocument();
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            PDPageContentStream cs = new PDPageContentStream(document, page);

            float y = 750;
            float margin = 50;

            // Title
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 18);
            cs.beginText();
            cs.newLineAtOffset(margin, y);
            cs.showText("SALES REPORT");
            cs.endText();
            y -= 25;

            // Date
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
            cs.beginText();
            cs.newLineAtOffset(margin, y);
            cs.showText("Date: " + LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
            cs.endText();
            y -= 30;

            // Headers
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 10);
            cs.beginText();
            cs.newLineAtOffset(margin, y);
            cs.showText("Product Name");
            cs.newLineAtOffset(300, 0);
            cs.showText("Total Profits");
            cs.endText();
            y -= 15;

            // Separator
            cs.moveTo(margin, y);
            cs.lineTo(545, y);
            cs.stroke();
            y -= 15;

            // Data
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
            float total = 0;

            for (Sale sale : totalSales) {
                if (y < 80) {
                    cs.close();
                    page = new PDPage(PDRectangle.A4);
                    document.addPage(page);
                    cs = new PDPageContentStream(document, page);
                    y = 750;
                }

                cs.beginText();
                cs.newLineAtOffset(margin, y);
                cs.showText(truncate(sale.getProductName(), 40));
                cs.newLineAtOffset(300, 0);
                cs.showText(String.format("$%.2f", sale.getTotalProfit()));
                cs.endText();

                total += sale.getTotalProfit();
                y -= 15;
            }

            y -= 10;
            cs.moveTo(margin, y);
            cs.lineTo(545, y);
            cs.stroke();
            y -= 20;

            // Total profits
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 12);
            cs.beginText();
            cs.newLineAtOffset(margin, y);
            cs.showText("TOTAL PROFITS: $" + String.format("%.2f", total));
            cs.endText();

            cs.close();
            document.save(fileName);
            document.close();

            System.out.println("✓ PDF saved: " + fileName);
            System.out.println();

        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    /**
     * Generates a complete inventory listing in PDF format.
     *
     * @param inventory list of all products in the inventory
     * @throws IOException if an error occurs while creating or saving the PDF file
     */
    public static void generateInventoryListingPDF(ArrayList<Product> inventory) {
        String fileName = getDirectoryPath() + generateFileName("Inventory_Listing");

        try {
            PDDocument document = new PDDocument();
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            PDPageContentStream cs = new PDPageContentStream(document, page);

            float y = 750;
            float margin = 40;

            // Title
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 16);
            cs.beginText();
            cs.newLineAtOffset(margin, y);
            cs.showText("COMPLETE INVENTORY LISTING");
            cs.endText();
            y -= 25;

            // Date
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 9);
            cs.beginText();
            cs.newLineAtOffset(margin, y);
            cs.showText("Date: " + LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
            cs.endText();
            y -= 25;

            // Headers
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 8);
            cs.beginText();
            cs.newLineAtOffset(margin, y);
            cs.showText("Name");
            cs.newLineAtOffset(80, 0);
            cs.showText("Category");
            cs.newLineAtOffset(70, 0);
            cs.showText("Price");
            cs.newLineAtOffset(50, 0);
            cs.showText("VAT");
            cs.newLineAtOffset(40, 0);
            cs.showText("Code");
            cs.newLineAtOffset(80, 0);
            cs.showText("Units");
            cs.newLineAtOffset(50, 0);
            cs.showText("Threshold");
            cs.endText();
            y -= 13;

            // Separator
            cs.moveTo(margin, y);
            cs.lineTo(555, y);
            cs.stroke();
            y -= 12;

            // Data
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 7);

            for (Product product : inventory) {
                if (y < 50) {
                    cs.close();
                    page = new PDPage(PDRectangle.A4);
                    document.addPage(page);
                    cs = new PDPageContentStream(document, page);
                    y = 750;
                }

                cs.beginText();
                cs.newLineAtOffset(margin, y);
                cs.showText(truncate(product.getProductName(), 13));
                cs.newLineAtOffset(80, 0);
                cs.showText(truncate(product.getCategory(), 11));
                cs.newLineAtOffset(70, 0);
                cs.showText(String.format("%.2f", product.getSalePrice()));
                cs.newLineAtOffset(50, 0);
                cs.showText(String.format("%.1f", product.getVATPercentage()));
                cs.newLineAtOffset(40, 0);
                cs.showText(truncate(product.getCode(), 12));
                cs.newLineAtOffset(80, 0);
                cs.showText(String.valueOf(product.getAvailableUnits()));
                cs.newLineAtOffset(50, 0);
                cs.showText(String.valueOf(product.getMinimumThreshold()));
                cs.endText();

                y -= 11;
            }

            cs.close();
            document.save(fileName);
            document.close();

            System.out.println("✓ PDF saved: " + fileName);
            System.out.println();

        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    /**
     * Determines the directory where PDF files will be saved.
     * <p>
     * The method attempts to locate the Downloads or Descargas folder,
     * depending on the operating system language. If neither exists,
     * it defaults to the user's home directory.
     *
     * @return absolute directory path where PDFs will be stored
     */
    private static String getDirectoryPath() {
        String homePath = System.getProperty("user.home");
        String dirPath = homePath + File.separator + "Downloads" + File.separator;

        File directory = new File(dirPath);

        if (!directory.exists()) {
            dirPath = homePath + File.separator + "Descargas" + File.separator;
            directory = new File(dirPath);

            if (!directory.exists()) {
                dirPath = homePath + File.separator;
            }
        }

        return dirPath;
    }

    /**
     * Generates a formatted PDF file name using the current date.
     *
     * @param baseName base name of the file
     * @return formatted file name ending in .pdf
     */
    private static String generateFileName(String baseName) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return baseName + "_" + LocalDateTime.now().format(formatter) + ".pdf";
    }

    /**
     * Truncates a string to a maximum length.
     * <p>
     * If the text exceeds the limit, it appends ".." at the end.
     *
     * @param text original text
     * @param max  maximum allowed length
     * @return truncated text
     */
    private static String truncate(String text, int max) {
        return text.length() > max ? text.substring(0, max - 2) + ".." : text;
    }
}
