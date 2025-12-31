# 📦 Inventory Control System

This project is a complete inventory control system that allows users to manage their inventory efficiently. It provides a
detailed CLI user-friendly interface for tasks such as adding a new products, modifying existing products, deleting products,
viewing inventory, and generating reports (it can show the report via CLI, or the user can generate a PDF report).

## Features

- **Complete management of products**
  - Register new products
  - Modify existing products
  - Delete products
  - Search products
  - View inventory

- **Sale system**
  - Register new sales
  - Automatic calculation of VAT (or taxes)
  - Automatic sort of the sales according to the profit (highest to least)
  - Accumulation of profit earned by product

- **Report system**
  - Current inventory report
  - Sales report
  - Full detailed report of inventory
  - Generate PDF file of each report

- **Warning system**
  - Notification of low stock levels

- **Restocking system**
  - Restocking system easy to use
  - Control of minimum threshold for restocking

## Requirements

- **Java JDK** 8 or higher
- **Apache PDFBox** 3.0.1 (included in '/lib')
- **Recommended IDE**: IntelliJ IDEA, NetBeans

## Installation

### Clone the repository
```bash
git clone https://github.com/sebastiant01/Inventory-Control-System.git
cd Inventory-Control-System
```

## Configure dependencies

#### IntelliJ IDEA

### Option 1:
1. `File` -> `Project Structure` -> `Libraries`
2. Click `+` → `Java`
3. Select the `pdfbox-3.0.1.jar` file located in the `/lib` directory.

### Option 2:
1. `File` -> `Project Structure` -> `Modules`
2. Click `+` -> `JARs or directories`
3. Select the `pdfbox-3.0.1.jar` file located in the `/lib` directory.

#### NetBeans

1. `Select the project and right-click on it` ->  `Properties`
2. `Libraries` -> Next to Classpath click `+` -> `JAR/Folder`
3. Select the `pdfbox-3.0.1.jar` file located in the `/lib` directory.

## Run

1. `Open the project in your IDE`
2. Execute the class `Main` located in `mains` package
3. Follow the instructions 


## 👤 Author

**[Sebastián Torres Cárdenas]**

- GitHub: [@sebastiant01](https://github.com/sebastiant01)
- Email: sebastiantorr017@gmail.com
- LinkedIn: [Sebastián Hernando Torres Cárdenas](https://www.linkedin.com/in/sebastian-torr)
