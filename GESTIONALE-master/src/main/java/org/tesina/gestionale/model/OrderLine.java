package org.tesina.gestionale.model;

/** One product line. Name, price and weight are a snapshot taken when the order was placed. */
public class OrderLine {
    private String productCode;
    private String productName;
    private double unitPrice;
    private double unitWeight;
    private int quantity;

    public OrderLine(String productCode, String productName, double unitPrice, double unitWeight, int quantity) {
        this.productCode = productCode;
        this.productName = productName;
        this.unitPrice = unitPrice;
        this.unitWeight = unitWeight;
        this.quantity = quantity;
    }

    public String getProductCode() { return productCode; }
    public String getProductName() { return productName; }
    public double getUnitPrice() { return unitPrice; }
    public double getUnitWeight() { return unitWeight; }
    public int getQuantity() { return quantity; }

    public double getSubtotal() { return unitPrice * quantity; }
    public double getTotalWeight() { return unitWeight * quantity; }
}