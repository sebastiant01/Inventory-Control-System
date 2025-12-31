package classes;

/**
 * This class exists to represent the record of a sale.
 * <p>
 * This class includes the product that was sold,
 * and the total profit earned from it.
 *
 * @author Sebastian T.
 * @version 1.0
 * @since 2025-06-12
 */

public class Sale {

    // The name of the product that was sold. 
    // Do not misinterpret it as the "Product" class attribute.
    private String productName;

    // Total profit of the sale (including VAT/taxes).
    private float totalProfit;

    /**
     * Class constructor, specifying the name of the product that
     * was sold, and the total profit earned.
     *
     * @param productName
     * @param totalProfit
     */
    public Sale(String productName, float totalProfit) {
        this.productName = productName;
        this.totalProfit = totalProfit;
    }

    /**
     * Get the name of the product sold.
     *
     * @return product's name
     */
    public String getProductName() {
        return productName;
    }

    /**
     * Sets a new product name. In case of a mistake in registering the sale.
     *
     * @param productName
     */
    public void setProductName(String productName) {
        this.productName = productName;
    }

    /**
     * Get the total profit earned from the sale.
     *
     * @return total profit of sale
     */
    public float getTotalProfit() {
        return totalProfit;
    }

    /**
     * Sets a new value of the profit.
     *
     * @param totalProfit
     */
    public void setTotalProfit(float totalProfit) {
        this.totalProfit = totalProfit;
    }
}
