package inventory_functionality;

import entity.Product;

import java.util.HashMap;

/**
 * This class contains the high-level operations available to interact
 * with the inventory system.
 * <p>
 * It acts as an intermediary between user input and the inventory logic,
 * handling validation, user interaction, and delegating tasks to the
 * underlying inventory methods.
 *
 * @author Sebastian T.
 * @version 2.0
 * @since 2025-12-28
 */
public class Methods extends Inventory {

    // Flag to validate user input.
    private boolean isValid;

    // Stores the quantity of products involved in an operation.
    private int productQuantity;

    /**
     * Receives and registers new products into the inventory.
     * <p>
     * This method asks the user how many products they want to register,
     * validates the input, receives the product data, and registers them
     * into the inventory.
     */
    public void receiveNewProducts() {
        do {
            System.out.println("How many products do you want to register?");
            productQuantity = sc.nextInt();

            isValid = verifyIsValid(productQuantity);

            if (!isValid) {
                System.out.println("Error: Enter a quantity greater than 0.");
            }
        } while (!isValid);

        HashMap<String, Product> currentProducts = receiveProducts(productQuantity);
        registerProductsInventory(currentProducts);
    }

    /**
     * Allows the user to modify an existing product.
     */
    public void modifyProduct() {
        if (inventoryIsEmpty()) {
            return;
        }

        updateProduct();
    }

    /**
     * Handles the sale of products from the inventory.
     * <p>
     * This method first checks if the inventory is empty, then asks
     * the user for the quantity of products to sell and processes
     * the sale.
     */
    public void sellProducts() {
        if (inventoryIsEmpty()) {
            return;
        }

        do {
            System.out.println("How many products do you want to sell?");
            productQuantity = sc.nextInt();

            isValid = verifyIsValid(productQuantity);

            if (!isValid) {
                System.out.println("Error: Enter a quantity greater than 0.");
            }
        } while (!isValid);

        sellProduct(productQuantity);
    }

    /**
     * Removes a product from the inventory by its code.
     * <p>
     * If the inventory is empty, the operation is aborted.
     */
    public void removeProduct() {
        if (inventoryIsEmpty()) {
            return;
        }

        System.out.println("Enter the product code to remove: ");
        String productCode = sc.nextLine();
        System.out.println();

        removeProduct(productCode);
    }

    /**
     * Searches for a product in the inventory by its code or name.
     * <p>
     * Displays the product information if found.
     */
    public void searchProduct() {
        if (inventoryIsEmpty()) {
            return;
        }

        System.out.println("Enter the product code or name to search: ");
        sc.nextLine();
        String searchTerm = sc.nextLine();
        System.out.println();

        searchProduct(searchTerm);
    }

    /**
     * Restocks existing products in the inventory.
     * <p>
     * Asks the user for the number of products to restock and
     * updates their quantities accordingly.
     */
    public void restockInventory() {
        if (inventoryIsEmpty()) {
            return;
        }

        do {
            System.out.println("How many products do you want to restock?");
            productQuantity = sc.nextInt();

            isValid = verifyIsValid(productQuantity);

            if (!isValid) {
                System.out.println("Error: Enter a quantity greater than 0.");
            }
        } while (!isValid);

        restockInventory(productQuantity);
    }

    /**
     * Displays a detailed inventory report on the console.
     */
    public void showInventoryReport() {
        if (inventoryIsEmpty()) {
            return;
        }

        printInventoryReport();
    }

    /**
     * Generates and exports the inventory report as a PDF file.
     */
    public void exportInventoryReportPDF() {
        if (inventoryIsEmpty()) {
            return;
        }

        generateInventoryReportPDF();
    }

    /**
     * Displays a sales report on the console.
     */
    public void showSalesReport() {
        printSalesReport();
    }

    /**
     * Generates and exports the sales report as a PDF file.
     */
    public void exportSalesReportPDF() {
        if (inventoryIsEmpty()) {
            return;
        }

        generateSalesReportPDF();
    }

    /**
     * Displays a list of all products currently stored in the inventory.
     */
    public void showInventoryListing() {
        if (inventoryIsEmpty()) {
            return;
        }

        printInventoryListing();
    }

    /**
     * Generates and exports the inventory listing as a PDF file.
     */
    public void exportInventoryListingPDF() {
        if (inventoryIsEmpty()) {
            return;
        }

        generateInventoryListingReportPDF();
    }

    /**
     * Validates that a numeric input is greater than zero.
     *
     * @param number the number to validate
     * @return {@code true} if the number is greater than zero,
     * {@code false} otherwise
     */
    private boolean verifyIsValid(int number) {
        return number > 0;
    }
}