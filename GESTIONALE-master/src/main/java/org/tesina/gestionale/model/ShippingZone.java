package org.tesina.gestionale.model;

import java.util.Locale;
import java.util.Set;

public enum ShippingZone {
    IT, EU, EXTRA;

    private static final Set<String> EU_COUNTRIES = Set.of(
            "AT", "BE", "BG", "HR", "CY", "CZ", "DK", "EE", "FI", "FR", "DE", "GR", "HU",
            "IE", "LV", "LT", "LU", "MT", "NL", "PL", "PT", "RO", "SK", "SI", "ES", "SE");

    /** IT -> IT, other EU members -> EU, everything else (UK, JP, ...) -> EXTRA. */
    public static ShippingZone fromCountry(String code) {
        if (code == null) return EXTRA;
        String c = code.trim().toUpperCase(Locale.ROOT);
        if (c.equals("IT")) return IT;
        return EU_COUNTRIES.contains(c) ? EU : EXTRA;
    }
}
