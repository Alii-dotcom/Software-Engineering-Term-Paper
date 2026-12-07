package org.tesina.gestionale.service;

/** Input validation for products and orders (no JavaFX, so it can be unit tested). */
public final class ProductValidator {
    private ProductValidator() {}

    public static String requireText(String text, String field) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " is required");
        }
        return text.trim();
    }

    public static double parseNonNegativeDouble(String text, String field) {
        double value;
        try {
            value = Double.parseDouble(text.trim().replace(',', '.'));
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException(field + " must be a number");
        }
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException(field + " must be a number");
        }
        if (value < 0) {
            throw new IllegalArgumentException(field + " cannot be negative");
        }
        return value;
    }

    public static int parseNonNegativeInt(String text, String field) {
        int value;
        try {
            value = Integer.parseInt(text.trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException(field + " must be a whole number");
        }
        if (value < 0) {
            throw new IllegalArgumentException(field + " cannot be negative");
        }
        return value;
    }

    public static int parsePositiveInt(String text, String field) {
        int value = parseNonNegativeInt(text, field);
        if (value == 0) {
            throw new IllegalArgumentException(field + " deve essere maggiore di zero");
        }
        return value;
    }
}