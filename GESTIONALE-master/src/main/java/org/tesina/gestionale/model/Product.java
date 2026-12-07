package org.tesina.gestionale.model;

/**
 * Field names match products.txt, so the existing file loads with Gson.
 * ASSUMPTION: quantityD = quantity Disponibile (in stock),
 *             quantityND = quantity Non Disponibile (e.g. in production).
 */
public class Product {
    /** Stock at or below this value (but above 0) counts as LOWSTOCK. */
    public static final int LOW_STOCK_THRESHOLD = 100;

    private String cod_p;
    private String name;
    private String description;
    private double price;      // price/piece
    private int quantityND;
    private int quantityD;
    private double weight;     // kg/piece
    private int quantity;
    private boolean discontinued; // missing in old JSON files -> false

    public Product(String cod_p, String name, String description, double price,
                   int quantityND, int quantityD, double weight) {
        this.cod_p = cod_p;
        this.name = name;
        this.description = description;
        this.price = price;
        this.quantityND = quantityND;
        this.quantityD = quantityD;
        this.weight = weight;
        this.quantity = 0;
    }

    /** Status is computed, not stored (paper: 4 statuses managed automatically). */
    public ProdStatus status() {
        if (discontinued) return ProdStatus.DISCONTINUED;
        if (quantityD <= 0) return ProdStatus.OUTOFSTOCK;
        if (quantityD <= LOW_STOCK_THRESHOLD) return ProdStatus.LOWSTOCK;
        return ProdStatus.INSTOCK;
    }

    public String getCod_p() { return cod_p; }
    public void setCod_p(String cod_p) { this.cod_p = cod_p; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getQuantityND() { return quantityND; }
    public void setQuantityND(int quantityND) { this.quantityND = quantityND; }

    public int getQuantityD() { return quantityD; }
    public void setQuantityD(int quantityD) { this.quantityD = quantityD; }

    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public boolean isDiscontinued() { return discontinued; }
    public void setDiscontinued(boolean discontinued) { this.discontinued = discontinued; }

    @Override
    public String toString() {
        return "Product: " + name + " (Code: " + cod_p + ", Price(/u): " + price
                + ", Weight(kg): " + weight + ", Available: " + quantityD
                + ", Not available: " + quantityND + ", Status: " + status() + ")";
    }
}