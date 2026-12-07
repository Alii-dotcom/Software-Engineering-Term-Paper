package org.tesina.gestionale.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProductTest {

    private Product product(int quantityD) {
        return new Product("1", "Articolo1", "Descrizione", 3.0, 0, quantityD, 1.3);
    }

    @Test
    void plentyOfStockIsInStock() {
        assertEquals(ProdStatus.INSTOCK, product(1000).status());
    }

    @Test
    void stockAtThresholdIsLowStock() {
        assertEquals(ProdStatus.LOWSTOCK, product(Product.LOW_STOCK_THRESHOLD).status());
    }

    @Test
    void justAboveThresholdIsInStock() {
        assertEquals(ProdStatus.INSTOCK, product(Product.LOW_STOCK_THRESHOLD + 1).status());
    }

    @Test
    void oneItemLeftIsLowStock() {
        assertEquals(ProdStatus.LOWSTOCK, product(1).status());
    }

    @Test
    void noStockIsOutOfStock() {
        assertEquals(ProdStatus.OUTOFSTOCK, product(0).status());
    }

    @Test
    void discontinuedWinsOverStock() {
        Product p = product(1000);
        p.setDiscontinued(true);
        assertEquals(ProdStatus.DISCONTINUED, p.status());
    }
}
