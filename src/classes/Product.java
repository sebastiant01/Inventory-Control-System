package classes;

/**
 * This class represents a product of the inventory.
 * <p>
 * This class stores all the information related to the product, such as: name,
 * price, category, code, minimum threshold to restock, and so on.
 *
 *
 * @author Sebastian T.
 * @version 1.0
 * @since 2025-06-12
 */

public class Product {

    // The name of the product.
    private String productName;

    // The category of the product.
    private String category;

    // The code of the product. The code is UNIQUE for each product.
    private String code;

    // The cost of the product without VAT (or before taxes).
    private float salePrice;

    // The VAT percentage applied to the product.
    private float VATPercentage;

    // The available units currently in the inventory.
    private int availableUnits;

    // The minimum threshold of units before restock.
    // when availableUnits <= minimumThreshold, it will generate a warning.
    private int minimumThreshold;

    /**
     * Class constructor with all the product's data.
     *
     * @param productName
     * @param category
     * @param salePrice
     * @param VATPercentage (must be >= 0)
     * @param code
     * @param availableUnits (must be > 0)
     * @param minimumThreshold
     */
    public Product(
        String productName,
        String category,
        float salePrice,
        float VATPercentage,
        String code,
        int availableUnits,
        int minimumThreshold
    ) {
        this.productName = productName;
        this.category = category;
        this.salePrice = salePrice;
        this.VATPercentage = VATPercentage;
        this.code = code;
        this.availableUnits = availableUnits;
        this.minimumThreshold = minimumThreshold;
    }

    /**
     * Obtain the category of the product.
     *
     * @return product's category
     */
    public String getCategory() {
        return category;
    }

    /**
     * Sets a new category for the product.
     *
     * @param category
     */
    public void setCategory(String category) {
        this.category = category;
    }

    /**
     * Obtains the name of the product.
     *
     * @return product's name
     */
    public String getProductName() {
        return productName;
    }

    /**
     * Sets a new name for the product.
     *
     * @param productName the product name to set
     */
    public void setProductName(String productName) {
        this.productName = productName;
    }

    /**
     * Obtains the unique code of the product.
     *
     * @return product's code
     */
    public String getCode() {
        return code;
    }

    /**
     * Sets a new code for the product.
     *
     * @param code the product code to set
     */
    public void setCode(String code) {
        this.code = code;
    }

    /**
     * Obtains the sale price of the product.
     *
     * @return product's sale price
     */
    public float getSalePrice() {
        return salePrice;
    }

    /**
     * Sets a new sale price for the product.
     *
     * @param salePrice the sale price to set
     */
    public void setSalePrice(float salePrice) {
        this.salePrice = salePrice;
    }

    /**
     * Obtains the VAT percentage applied to the product.
     *
     * @return VAT percentage
     */
    public float getVATPercentage() {
        return VATPercentage;
    }

    /**
     * Sets a new VAT percentage for the product.
     *
     * @param VATPercentage the VAT percentage to set
     */
    public void setVATPercentage(float VATPercentage) {
        this.VATPercentage = VATPercentage;
    }

    /**
     * Obtains the number of available units in stock.
     *
     * @return available units
     */
    public int getAvailableUnits() {
        return availableUnits;
    }

    /**
     * Sets the number of available units in stock.
     *
     * @param availableUnits the available units to set
     */
    public void setAvailableUnits(int availableUnits) {
        this.availableUnits = availableUnits;
    }

    /**
     * Obtains the minimum stock threshold. If the available units fall below
     * this value, restocking may be required.
     *
     * @return minimum stock threshold
     */
    public int getMinimumThreshold() {
        return minimumThreshold;
    }

    /**
     * Sets the minimum stock threshold for the product.
     *
     * @param minimumThreshold the minimum threshold to set
     */
    public void setMinimumThreshold(int minimumThreshold) {
        this.minimumThreshold = minimumThreshold;
    }
}
