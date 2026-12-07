package org.tesina.gestionale.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProductValidatorTest {

    @Test // TC-06
    void rejectsTextQuantity() {
        assertThrows(IllegalArgumentException.class,
                () -> ProductValidator.parseNonNegativeInt("ABC", "Quantity"));
    }

    @Test // TC-06
    void rejectsDecimalQuantity() {
        assertThrows(IllegalArgumentException.class,
                () -> ProductValidator.parseNonNegativeInt("1.5", "Quantity"));
    }

    @Test
    void rejectsEmptyQuantity() {
        assertThrows(IllegalArgumentException.class,
                () -> ProductValidator.parseNonNegativeInt("", "Quantity"));
    }

    @Test
    void rejectsNullQuantity() {
        assertThrows(IllegalArgumentException.class,
                () -> ProductValidator.parseNonNegativeInt(null, "Quantity"));
    }

    @Test
    void rejectsNegativeQuantity() {
        assertThrows(IllegalArgumentException.class,
                () -> ProductValidator.parseNonNegativeInt("-3", "Quantity"));
    }

    @Test // TC-07
    void rejectsNegativePrice() {
        assertThrows(IllegalArgumentException.class,
                () -> ProductValidator.parseNonNegativeDouble("-15.50", "Price"));
    }

    @Test
    void rejectsTextPrice() {
        assertThrows(IllegalArgumentException.class,
                () -> ProductValidator.parseNonNegativeDouble("abc", "Price"));
    }

    @Test
    void rejectsNaNAndInfinity() {
        assertThrows(IllegalArgumentException.class,
                () -> ProductValidator.parseNonNegativeDouble("NaN", "Price"));
        assertThrows(IllegalArgumentException.class,
                () -> ProductValidator.parseNonNegativeDouble("Infinity", "Price"));
    }

    @Test
    void acceptsCommaAsDecimalSeparator() {
        assertEquals(15.5, ProductValidator.parseNonNegativeDouble("15,5", "Price"), 0.0001);
    }

    @Test
    void acceptsZeroPrice() {
        assertEquals(0.0, ProductValidator.parseNonNegativeDouble("0", "Price"), 0.0001);
    }

    @Test
    void acceptsValidQuantity() {
        assertEquals(10, ProductValidator.parseNonNegativeInt(" 10 ", "Quantity"));
    }

    @Test
    void positiveIntRejectsZero() {
        assertThrows(IllegalArgumentException.class,
                () -> ProductValidator.parsePositiveInt("0", "Quantity"));
    }

    @Test
    void positiveIntAcceptsOne() {
        assertEquals(1, ProductValidator.parsePositiveInt("1", "Quantity"));
    }

    @Test
    void requireTextRejectsBlank() {
        assertThrows(IllegalArgumentException.class, () -> ProductValidator.requireText("   ", "Name"));
        assertThrows(IllegalArgumentException.class, () -> ProductValidator.requireText(null, "Name"));
    }

    @Test
    void requireTextTrims() {
        assertEquals("Item", ProductValidator.requireText("  Item ", "Name"));
    }
}
