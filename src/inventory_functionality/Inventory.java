package inventory_functionality;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.time.LocalDate;

import entity.*;

/**
 * This class manages the core inventory logic using HashMap for efficient operations.
 * <p>
 * It handles product registration, removal, searching, restocking,
 * sales processing, report generation, and PDF exporting.
 * <p>
 * Products are stored using their code as the key for O(1) lookup time.
 * Uses {@link BigDecimal} for precise monetary calculations.
 *
 * @author Sebastian T.
 * @version 2.0
 * @since 2025-12-28
 */
public class Inventory {

    /**
     * Stores all registered products in the inventory.
     * Key: Product code (unique identifier)
     * Value: Product object
     */
    protected final static HashMap<String, Product> inventory = new HashMap<>();

    /**
     * Stores all registered sales, grouped by product name.
     * Key: Product name
     * Value: Sale object containing accumulated profits
     */
    protected final static HashMap<String, Sale> totalSales = new HashMap<>();

    /**
     * Scanner used for console input.
     */
    protected static Scanner sc = new Scanner(System.in);

    /**
     * Current system date used for report generation.
     */
    private static LocalDate currentDate = LocalDate.now();

    // ----------------------------- Product introduction and registration -----------------------------

    /**
     * Receives multiple products from user input.
     * <p>
     * Prompts the user for product details such as name, category,
     * price, VAT, code, units, and minimum threshold.
     *
     * @param quantity number of products to receive
     * @return a HashMap of {@link Product} objects with code as key
     * @throws java.util.InputMismatchException if invalid input type is entered
     */
    protected HashMap<String, Product> receiveProducts(int quantity) {
        String productName, category, code;
        BigDecimal price, VAT;
        int productUnits, minimumThreshold;

        HashMap<String, Product> products = new HashMap<>();
        System.out.println();

        for (int i = 0; i < quantity; i++) {
            sc.nextLine();
            System.out.println("Product #" + (i + 1));

            System.out.println("Enter the product name: ");
            productName = sc.nextLine().strip();

            System.out.println("Enter its category (e.g., accessory, electronics...): ");
            category = sc.nextLine().strip();

            System.out.println("Enter the price of this product: ");
            price = sc.nextBigDecimal();

            if (price.compareTo(BigDecimal.ZERO) <= 0) {
                System.out.println("Error: Product's price must be greater than zero.");
                System.out.println();
                i--;
                quantity--;
                continue;
            }

            System.out.println("Enter the VAT percentage of the product: ");
            VAT = sc.nextBigDecimal();

            if (VAT.compareTo(BigDecimal.ZERO) < 0) {
                System.out.println("Error: VAT percentage cannot be negative.");
                System.out.println();
                i--;
                quantity--;
                continue;
            }

            System.out.println("Enter the product code: ");
            sc.nextLine();
            code = sc.nextLine().strip().toUpperCase();

            // Check if code already exists
            if (inventory.containsKey(code) || products.containsKey(code)) {
                System.out.println("Error: This code already exists.");
                System.out.println();
                i--;
                quantity--;
                continue;
            }

            System.out.println("Enter the product units: ");
            productUnits = sc.nextInt();

            if (productUnits <= 0) {
                System.out.println("Error: You cannot enter negative quantities or equal to zero.");
                System.out.println();
                sc.nextLine();
                i--;
                quantity--;
                continue;
            }

            System.out.println("Enter the minimum threshold to restock the product: ");
            minimumThreshold = sc.nextInt();

            Product newProduct = new Product(productName, category, price, VAT, code, productUnits, minimumThreshold);
            products.put(code, newProduct);

            System.out.println();
        }

        return products;
    }

    /**
     * Registers products into the inventory.
     * <p>
     * If a product code already exists, its available units are increased.
     * Otherwise, the product is added as new.
     *
     * @param products HashMap of products to register (key: code, value: Product)
     */
    protected void registerProductsInventory(HashMap<String, Product> products) {
        for (Map.Entry<String, Product> entry : products.entrySet()) {
            String code = entry.getKey();
            Product product = entry.getValue();

            if (inventory.containsKey(code)) {
                // Product exists, add units
                Product existing = inventory.get(code);
                existing.setAvailableUnits(existing.getAvailableUnits() + product.getAvailableUnits());
                System.out.println("Added " + product.getAvailableUnits() + " units to existing product: " + product.getProductName());
            } else {
                // New product
                inventory.put(code, product);
                System.out.println("New product registered: " + product.getProductName());
            }
        }
    }

    /**
     * Removes a product from the inventory by its code.
     *
     * @param productCode code of the product to remove
     */
    protected void removeProduct(String productCode) {
        productCode = productCode.toUpperCase();

        if (inventory.containsKey(productCode)) {
            Product removed = inventory.remove(productCode);
            System.out.println("Product \"" + removed.getProductName() + "\" removed successfully.");
        } else {
            System.out.println("Product not found.");
        }
    }

    /**
     * Searches for a product in the inventory by code or name.
     *
     * @param searchTerm code or name of the product to search
     */
    protected void searchProduct(String searchTerm) {
        searchTerm = searchTerm.strip();

        // First try to search by code
        Product product = inventory.get(searchTerm.toUpperCase());

        // If not found by code, search by name
        if (product == null) {
            for (Product p : inventory.values()) {
                if (p.getProductName().equalsIgnoreCase(searchTerm)) {
                    product = p;
                    break;
                }
            }
        }

        if (product != null) {
            System.out.printf("Product found:%n");
            System.out.printf("Name: %s%n", product.getProductName());
            System.out.printf("Code: %s%n", product.getCode());
            System.out.printf("Category: %s%n", product.getCategory());
            System.out.printf("Price: $%s%n", product.getSalePrice().setScale(2, RoundingMode.HALF_UP));
            System.out.printf("VAT: %s%%%n", product.getVATPercentage().setScale(2, RoundingMode.HALF_UP));
            System.out.printf("Available units: %d%n", product.getAvailableUnits());
            System.out.printf("Minimum threshold: %d%n", product.getMinimumThreshold());
        } else {
            System.out.println("Product not found.");
        }
    }

    /**
     * Updates the information of a product stored in the inventory.
     * <p>
     * This method searches for a product by code or name and allows
     * the user to modify its attributes such as name, category, price,
     * VAT percentage, or minimum stock threshold.
     * </p>
     */
    protected void updateProduct() {
        System.out.println("Enter the product code or name to update: ");
        sc.nextLine();
        String searchTerm = sc.nextLine().strip();

        // Search by code first
        Product product = inventory.get(searchTerm.toUpperCase());

        // If not found, search by name
        if (product == null) {
            for (Product p : inventory.values()) {
                if (p.getProductName().equalsIgnoreCase(searchTerm)) {
                    product = p;
                    break;
                }
            }
        }

        if (product == null) {
            System.out.println("Product not found.");
            return;
        }

        System.out.println("What do you want to update?");
        System.out.println("1. Name of the product");
        System.out.println("2. Category");
        System.out.println("3. Code");
        System.out.println("4. Price");
        System.out.println("5. VAT percentage");
        System.out.println("6. Minimum threshold");

        int option;
        while (true) {
            System.out.print("Option: ");

            try {
                option = sc.nextInt();
            } catch (InputMismatchException e) {
                System.out.println("Error: Please enter a valid number.");
                sc.nextLine();
                continue;
            }

            if (option < 1 || option > 6) {
                System.out.println("Please enter a number between 1 and 6.");
            } else {
                break;
            }
        }

        sc.nextLine();
        System.out.println();
        boolean isValid = true;
        String oldCode = product.getCode();

        switch (option) {
            case 1:
                System.out.print("Type the new name for the product: ");
                String name = sc.nextLine().strip();
                product.setProductName(name);
                break;

            case 2:
                System.out.print("Type the new category for the product: ");
                String category = sc.nextLine().strip();
                product.setCategory(category);
                break;

            case 3:
                System.out.print("Type the new code for the product: ");
                String newCode = sc.nextLine().strip().toUpperCase();

                if (inventory.containsKey(newCode) && !newCode.equals(oldCode)) {
                    System.out.println("Error: This code already exists.");
                    isValid = false;
                } else {
                    // Remove old entry and add with new code
                    inventory.remove(oldCode);
                    product.setCode(newCode);
                    inventory.put(newCode, product);
                }
                break;

            case 4:
                System.out.print("Type the new price for the product: ");
                BigDecimal price = sc.nextBigDecimal();

                if (price.compareTo(BigDecimal.ZERO) <= 0) {
                    System.out.println("Error: Price value is not valid.");
                    isValid = false;
                } else {
                    product.setSalePrice(price);
                }
                break;

            case 5:
                System.out.print("Type the new VAT percentage for the product: ");
                BigDecimal VAT = sc.nextBigDecimal();

                if (VAT.compareTo(BigDecimal.ZERO) < 0) {
                    System.out.println("Error: VAT percentage is not valid.");
                    isValid = false;
                } else {
                    product.setVATPercentage(VAT);
                }
                break;

            case 6:
                System.out.print("Type the new minimum threshold for the product: ");
                int threshold = sc.nextInt();

                if (threshold < 0) {
                    System.out.println("Error: The minimum threshold is not valid.");
                    isValid = false;
                } else {
                    product.setMinimumThreshold(threshold);
                }
                break;
        }

        if (isValid) {
            System.out.println("Information of the product modified correctly.");
        } else {
            System.out.println("Error: The information couldn't be modified.");
        }
    }

    /**
     * Restocks existing products in the inventory.
     *
     * @param productQuantity number of products to restock
     * @throws java.util.InputMismatchException if invalid input type is entered
     */
    protected void restockInventory(int productQuantity) {
        int unitsToRestock;
        String searchTerm;

        for (int i = 0; i < productQuantity; i++) {
            System.out.println("Enter product code or name to restock:");
            sc.nextLine();
            searchTerm = sc.nextLine().strip();

            // Search by code first
            Product product = inventory.get(searchTerm.toUpperCase());

            // If not found, search by name
            if (product == null) {
                for (Product p : inventory.values()) {
                    if (p.getProductName().equalsIgnoreCase(searchTerm)) {
                        product = p;
                        break;
                    }
                }
            }

            if (product == null) {
                System.out.println("Error: Product not found.");
                continue;
            }

            System.out.println("How many units are you going to add?");
            unitsToRestock = sc.nextInt();

            if (unitsToRestock <= 0) {
                System.out.println("Error: You cannot enter negative quantities or equal to zero.");
                continue;
            }

            product.setAvailableUnits(product.getAvailableUnits() + unitsToRestock);
            System.out.println("Successfully added " + unitsToRestock + " units to " + product.getProductName());
        }
    }

    // ----------------------------- Sales management -----------------------------

    /**
     * Registers a sale and accumulates profit per product.
     *
     * @param productName name of the sold product
     * @param saleCost    total cost of the sale
     */
    protected void saleRegistration(String productName, BigDecimal saleCost) {
        String key = productName.toLowerCase();

        if (totalSales.containsKey(key)) {
            // Accumulate profit
            Sale existingSale = totalSales.get(key);
            existingSale.setTotalProfit(existingSale.getTotalProfit().add(saleCost));
        } else {
            // New sale
            totalSales.put(key, new Sale(productName, saleCost));
        }
    }

    /**
     * Processes the sale of one or more products.
     *
     * @param productQuantity number of different products to sell
     * @throws java.util.InputMismatchException if invalid input type is entered
     */
    protected void sellProduct(int productQuantity) {
        String searchTerm;
        int unitsToBuy;
        BigDecimal saleCost, totalCost = BigDecimal.ZERO;

        System.out.println();

        for (int i = 0; i < productQuantity; i++) {
            System.out.println("Product #" + (i + 1));
            System.out.println("Enter the product code or name: ");
            searchTerm = sc.nextLine().strip();

            // Search by code first
            Product product = inventory.get(searchTerm.toUpperCase());

            // If not found, search by name
            if (product == null) {
                for (Product p : inventory.values()) {
                    if (p.getProductName().equalsIgnoreCase(searchTerm)) {
                        product = p;
                        break;
                    }
                }
            }

            if (product == null) {
                System.out.printf("Error: The product was not found.%n");
                productQuantity--;
                i--;
                continue;
            }

            System.out.println("Enter the quantity of units to buy: ");
            unitsToBuy = sc.nextInt();

            if (unitsToBuy <= 0) {
                System.out.println("Error: You cannot enter negative quantities or equal to zero.");
                productQuantity--;
                i--;
                sc.nextLine();
                continue;
            }
            sc.nextLine();

            if (product.getAvailableUnits() == 0 || unitsToBuy > product.getAvailableUnits()) {
                System.out.println("Error: Insufficient stock available.");
                System.out.println("Available: " + product.getAvailableUnits() + " units");
                productQuantity--;
                i--;
                continue;
            }

            product.setAvailableUnits(product.getAvailableUnits() - unitsToBuy);

            // Calculate sale cost with VAT
            // Formula: (price * units) * (1 + VAT/100)
            BigDecimal basePrice = product.getSalePrice().multiply(new BigDecimal(unitsToBuy));
            BigDecimal vatMultiplier = BigDecimal.ONE.add(product.getVATPercentage().divide(new BigDecimal(100), 4, RoundingMode.HALF_UP));
            saleCost = basePrice.multiply(vatMultiplier).setScale(2, RoundingMode.HALF_UP);

            totalCost = totalCost.add(saleCost);

            saleRegistration(product.getProductName(), saleCost);
            System.out.println("Sale registered successfully.");
        }

        if (!totalSales.isEmpty() && totalCost.compareTo(BigDecimal.ZERO) > 0) {
            System.out.println();
            System.out.printf("The total cost of this purchase (VAT included) is: $%s%n",
                    totalCost.setScale(2, RoundingMode.HALF_UP));
        }
    }

    // ----------------------------- Reports and listings --------------------------------------

    /**
     * Prints a summarized inventory report to the console.
     */
    protected void printInventoryReport() {
        System.out.printf("Report date: %s%n", currentDate);
        int totalProductCounter = 0;

        System.out.printf("%-25s %-20s %-22s %-15s%n",
                "Product name", "Product code", "Available units", "Minimum threshold");
        System.out.println("---------------------------------------------------------------------------------------");

        for (Product product : inventory.values()) {
            System.out.printf("%-25s %-20s %-22d %-15d%n",
                    product.getProductName(), product.getCode(),
                    product.getAvailableUnits(), product.getMinimumThreshold());

            totalProductCounter += product.getAvailableUnits();
        }

        System.out.println("---------------------------------------------------------------------------------------");
        System.out.printf("Total quantity of products: %d%n", totalProductCounter);
        System.out.println();

        // Warnings
        for (Product product : inventory.values()) {
            if (product.getAvailableUnits() == 0) {
                System.out.printf("Warning! The product \"%s\" has 0 available units.%n",
                        product.getProductName());
            } else if (product.getAvailableUnits() <= product.getMinimumThreshold()) {
                System.out.printf("Warning! The product \"%s\" is below the minimum threshold.%n",
                        product.getProductName());
            }
        }
    }

    /**
     * Prints a sales report to the console, sorted by profit (highest first).
     */
    protected void printSalesReport() {
        if (totalSales.isEmpty()) {
            System.out.println("There hasn't been any sales made.");
            return;
        }

        System.out.printf("Report date: %s%n", currentDate);
        System.out.printf("%-26s %-30s%n", "Product name", "Total product profits");
        System.out.println("---------------------------------------------------------");

        ArrayList<Sale> salesList = new ArrayList<>(totalSales.values());
        salesList.sort(Comparator.comparing(Sale::getTotalProfit).reversed());

        BigDecimal totalReportProfit = BigDecimal.ZERO;
        for (Sale sale : salesList) {
            System.out.printf("%-26s $%-29s%n",
                    sale.getProductName(),
                    sale.getTotalProfit().setScale(2, RoundingMode.HALF_UP));
            totalReportProfit = totalReportProfit.add(sale.getTotalProfit());
        }

        System.out.println("---------------------------------------------------------");
        System.out.printf("Total profits: $%s%n", totalReportProfit.setScale(2, RoundingMode.HALF_UP));
    }

    /**
     * Prints a full inventory listing to the console.
     */
    protected void printInventoryListing() {
        System.out.printf("Report date: %s%n", currentDate);

        System.out.printf("%-20s %-15s %-12s %-10s %-12s %-10s %-10s%n",
                "Name", "Category", "Price", "VAT (%)", "Code", "Units", "Threshold");
        System.out.println("--------------------------------------------------------------------------------------------");

        for (Product product : inventory.values()) {
            System.out.printf("%-20s %-15s $%-11s %-10s %-12s %-10d %-10d%n",
                    product.getProductName(),
                    product.getCategory(),
                    product.getSalePrice().setScale(2, RoundingMode.HALF_UP),
                    product.getVATPercentage().setScale(2, RoundingMode.HALF_UP),
                    product.getCode(),
                    product.getAvailableUnits(),
                    product.getMinimumThreshold());
        }
    }

    /**
     * Generates the inventory report as a PDF file.
     */
    protected void generateInventoryReportPDF() {
        PDFGenerator.generateInventoryReportPDF(inventory);
    }

    /**
     * Generates the sales report as a PDF file.
     */
    protected void generateSalesReportPDF() {
        PDFGenerator.generateSalesReportPDF(totalSales);
    }

    /**
     * Generates the inventory listing as a PDF file.
     */
    protected void generateInventoryListingReportPDF() {
        PDFGenerator.generateInventoryListingPDF(inventory);
    }

    // ------------------------------------- VALIDATION ----------------------------------------------------

    /**
     * Checks whether the inventory is empty.
     *
     * @return {@code true} if the inventory is empty, {@code false} otherwise
     */
    protected boolean inventoryIsEmpty() {
        if (inventory.isEmpty()) {
            System.out.println("Error: The inventory has no items.");
            return true;
        }
        return false;
    }
}