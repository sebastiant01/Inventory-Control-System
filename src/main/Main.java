package main;

import functionality.Methods;
import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * Main entry point of the inventory management system.
 * <p>
 * This class controls the execution flow of the application.
 * It displays the initial instructions, shows the available
 * operations menu, and handles user input to invoke the
 * corresponding inventory actions.
 * </p>
 *
 * <p>
 * All business logic and inventory operations are delegated
 * to the {@link functionality.Methods} class.
 * </p>
 *
 * @author Sebastian T.
 * @version 1.0
 * @since 2025-06-12
 */
public class Main {

    // Scanner used to read user input from the console.
    static Scanner sc = new Scanner(System.in);

    // Instance used to access inventory operations.
    static Methods methods = new Methods();

    /**
     * Executes the inventory management system.
     * <p>
     * This method displays the welcome message, manages the
     * main interaction loop, validates user input, and executes
     * the selected operations until the user decides to exit
     * the application.
     * </p>
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        System.out.println("Welcome to the inventory management system.");
        System.out.println(
            "This system is used to interact with inventory and perform logistics operations."
        );
        System.out.println();
        System.out.println("In this system, you can: ");
        System.out.println("- Register new products in the inventory.");
        System.out.println("- Sell products.");
        System.out.println("- Search for products.");
        System.out.println("- Modify an existing product.");
        System.out.println("- Delete products.");
        System.out.println("- Restock the inventory when necessary.");
        System.out.println(
            "- Generate PDF reports for both sales made and current inventory."
        );
        System.out.println();

        while (true) {
            System.out.println(
                "Do you want to perform an operation? (Type yes or no)"
            );
            String response = sc.nextLine();

            // We receive the input and verify whether to continue or not.
            if (response.equalsIgnoreCase("yes")) {
                break;
            } else if (response.equalsIgnoreCase("no")) {
                return;
            } else {
                System.out.println("Error: Enter a valid response.");
            }
        }

        int operationNumber;
        while (true) {
            System.out.println();
            System.out.println(
                "Perfect. The following options are shown below: "
            );
            System.out.println("1.- Register new products in the inventory.");
            System.out.println("2.- Sell products.");
            System.out.println("3.- Remove a product.");
            System.out.println("4.- Search for a product.");
            System.out.println("5.- Modify an existing product.");
            System.out.println("6.- Restock the inventory.");
            System.out.println("7.- Show the current inventory.");
            System.out.println("8.- Generate current inventory report (PDF).");
            System.out.println("9.- Show the sales report.");
            System.out.println("10.- Generate sales report (PDF).");
            System.out.println("11.- Show complete detailed inventory (PDF).");
            System.out.println(
                "12.- Generate the complete inventory report (PDF)."
            );
            System.out.println();
            System.out.println(
                "To perform an operation, type the number assigned to the operation."
            );
            System.out.println(
                "Example: 1, the operation would be register new product."
            );
            System.out.println();

            while (true) {
                System.out.print("Operation: ");

                try {
                    operationNumber = sc.nextInt();
                } catch (InputMismatchException e) {
                    System.out.println("Error: Please enter a valid number.");
                    sc.nextLine();
                    continue;
                }

                if (operationNumber < 1 || operationNumber > 12) {
                    System.out.println(
                        "Please enter a number between 1 and 12."
                    );
                } else {
                    break;
                }
            }

            System.out.println();
            switch (operationNumber) {
                case 1:
                    methods.receiveNewProducts();
                    break;
                case 2:
                    methods.sellProducts();
                    break;
                case 3:
                    methods.removeProduct();
                    break;
                case 4:
                    methods.searchProduct();
                    break;
                case 5:
                    methods.modifyProduct();
                    break;
                case 6:
                    methods.restockInventory();
                    break;
                case 7:
                    methods.showInventoryReport();
                    break;
                case 8:
                    methods.exportInventoryReportPDF();
                    break;
                case 9:
                    methods.showSalesReport();
                    break;
                case 10:
                    methods.exportSalesReportPDF();
                    break;
                case 11:
                    methods.showInventoryListing();
                    break;
                case 12:
                    methods.exportInventoryListingPDF();
                    break;
            }

            System.out.println();
            sc.nextLine();

            // I use while (true) loops to repeat the code block until
            // receiving a valid input.
            while (true) {
                System.out.println(
                    "Do you want to perform another operation? (Type \"yes\" to proceed, or \"no\" to stop)."
                );
                String response = sc.nextLine();

                if (response.equalsIgnoreCase("yes")) {
                    break;
                } else if (response.equalsIgnoreCase("no")) {
                    return;
                } else {
                    System.out.println("Error: Enter a valid response.");
                    System.out.println();
                }
            }
        }
    }
}
