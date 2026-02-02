package inventory_functionality;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import entity.*;

/**
 * Generates PDF reports for inventory and sales data.
 * <p>
 * This class uses Apache PDFBox to create professional PDF documents
 * that are saved in the user's Downloads folder.
 * <p>
 * Supports inventory reports, sales reports, and complete inventory listings.
 * Uses {@link BigDecimal} for precise monetary formatting.
 *
 * @author Sebastian T.
 * @version 2.0
 * @since 2025-12-28
 */
public class PDFGenerator {

    /**
     * Generates an inventory report PDF file.
     * <p>
     * The report includes product name, code, available units, and minimum threshold.
     * It also displays warnings for products with low or zero stock.
     *
     * @param inventory HashMap containing all products (key: code, value: Product)
     */
    public static void generateInventoryReportPDF(HashMap<String, Product> inventory) {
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
            cs.showText("Date: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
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

            ArrayList<Product> productList = new ArrayList<>(inventory.values());

            for (Product product : productList) {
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
            boolean hasWarnings = false;

            for (Product product : productList) {
                if (y < 50) {
                    break;
                }

                if (product.getAvailableUnits() == 0) {
                    cs.beginText();
                    cs.newLineAtOffset(margin, y);
                    cs.showText("* " + truncate(product.getProductName(), 30) + " has 0 units");
                    cs.endText();
                    y -= 13;
                    hasWarnings = true;
                } else if (product.getAvailableUnits() <= product.getMinimumThreshold()) {
                    cs.beginText();
                    cs.newLineAtOffset(margin, y);
                    cs.showText("* " + truncate(product.getProductName(), 30) + " is low ("
                            + product.getAvailableUnits() + " units)");
                    cs.endText();
                    y -= 13;
                    hasWarnings = true;
                }
            }

            if (!hasWarnings && y >= 50) {
                cs.beginText();
                cs.newLineAtOffset(margin, y);
                cs.showText("No warnings - All products are adequately stocked.");
                cs.endText();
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
     * Generates a sales report PDF file.
     * <p>
     * The report lists all products sold with their accumulated profits,
     * sorted from highest to lowest profit.
     *
     * @param totalSales HashMap containing all sales (key: product name, value: Sale)
     */
    public static void generateSalesReportPDF(HashMap<String, Sale> totalSales) {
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
            cs.showText("Date: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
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
            BigDecimal total = BigDecimal.ZERO;

            ArrayList<Sale> salesList = new ArrayList<>(totalSales.values());
            salesList.sort(Comparator.comparing(Sale::getTotalProfit).reversed());

            for (Sale sale : salesList) {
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
                cs.showText("$" + sale.getTotalProfit().setScale(2, RoundingMode.HALF_UP).toString());
                cs.endText();

                total = total.add(sale.getTotalProfit());
                y -= 15;
            }

            y -= 10;
            cs.moveTo(margin, y);
            cs.lineTo(545, y);
            cs.stroke();
            y -= 20;

            // Total
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 12);
            cs.beginText();
            cs.newLineAtOffset(margin, y);
            cs.showText("TOTAL PROFITS: $" + total.setScale(2, RoundingMode.HALF_UP).toString());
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
     * Generates a complete inventory listing PDF file.
     * <p>
     * The report includes all product details: name, category, price,
     * VAT percentage, code, units, and minimum threshold.
     *
     * @param inventory HashMap containing all products (key: code, value: Product)
     */
    public static void generateInventoryListingPDF(HashMap<String, Product> inventory) {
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
            cs.showText("Date: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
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

            ArrayList<Product> productList = new ArrayList<>(inventory.values());

            for (Product product : productList) {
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
                cs.showText(product.getSalePrice().setScale(2, RoundingMode.HALF_UP).toString());
                cs.newLineAtOffset(50, 0);
                cs.showText(product.getVATPercentage().setScale(1, RoundingMode.HALF_UP).toString());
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
     * Gets the directory path for saving PDF files.
     * <p>
     * Attempts to save in Downloads folder, falling back to Descargas
     * (Spanish) or user home directory if not found.
     *
     * @return the directory path as a String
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
     * Generates a unique filename with timestamp.
     *
     * @param baseName the base name of the file (e.g., "Inventory_Report")
     * @return the complete filename with timestamp and .pdf extension
     */
    private static String generateFileName(String baseName) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return baseName + "_" + LocalDateTime.now().format(formatter) + ".pdf";
    }

    /**
     * Truncates text to fit within PDF column width.
     *
     * @param text the text to truncate
     * @param max  the maximum length allowed
     * @return the truncated text with ".." appended if it was too long
     */
    private static String truncate(String text, int max) {
        if (text.length() <= max) {
            return text;
        }
        return text.substring(0, max - 2) + "..";
    }
}