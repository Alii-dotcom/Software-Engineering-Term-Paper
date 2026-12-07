package org.tesina.gestionale.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShippingZoneTest {

    @Test
    void italyIsIt() {
        assertEquals(ShippingZone.IT, ShippingZone.fromCountry("IT"));
    }

    @Test
    void otherEuCountriesAreEu() {
        assertEquals(ShippingZone.EU, ShippingZone.fromCountry("FR"));
        assertEquals(ShippingZone.EU, ShippingZone.fromCountry("es"));
    }

    @Test
    void nonEuCountriesAreExtra() {
        assertEquals(ShippingZone.EXTRA, ShippingZone.fromCountry("UK"));
        assertEquals(ShippingZone.EXTRA, ShippingZone.fromCountry("JP"));
        assertEquals(ShippingZone.EXTRA, ShippingZone.fromCountry(null));
    }
}
