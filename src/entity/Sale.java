package entity;

import java.math.BigDecimal;

/**
 * This class exists to represent the record of a sale.
 * <p>
 * This class includes the product that was sold,
 * and the total profit earned from it.
 * <p>
 * Uses {@link BigDecimal} for precise monetary calculations.
 *
 * @author Sebastian T.
 * @version 2.0
 * @since 2025-12-28
 */
public class Sale {

    // The name of the product that was sold.
    // Do not misinterpret it as the "Product" class attribute.
    private String productName;

    // Total profit of the sale (including VAT/taxes).
    private BigDecimal totalProfit;

    /**
     * Class constructor, specifying the name of the product that
     * was sold, and the total profit earned.
     *
     * @param productName the name of the sold product
     * @param totalProfit the total profit (must be > 0)
     */
    public Sale(String productName, BigDecimal totalProfit) {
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
     * @param productName the new product name
     */
    public void setProductName(String productName) {
        this.productName = productName;
    }

    /**
     * Get the total profit earned from the sale.
     *
     * @return total profit of sale as BigDecimal
     */
    public BigDecimal getTotalProfit() {
        return totalProfit;
    }

    /**
     * Sets a new value of the profit.
     *
     * @param totalProfit the new total profit
     */
    public void setTotalProfit(BigDecimal totalProfit) {
        this.totalProfit = totalProfit;
    }
}