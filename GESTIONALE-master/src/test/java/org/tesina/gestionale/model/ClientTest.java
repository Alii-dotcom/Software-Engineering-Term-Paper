package org.tesina.gestionale.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClientTest {

    private Client newClient() {
        return new Client("Client1", "Rue de France", "Cannes", "-", "FR", "", "11223344556",
                "FR0000000000999999999955555");
    }

    @Test
    void constructorStoresVatNumber() {
        assertEquals("11223344556", newClient().getPIva());
    }

    @Test // TC-01
    void solventWhenDebtWithinFido() {
        Client c = newClient();
        c.setFidoX(1000);
        c.setCurrDebt(1000);
        assertTrue(c.checkSolvency());
    }

    @Test // TC-03
    void notSolventWhenDebtExceedsFido() {
        Client c = newClient();
        c.setFidoX(1000);
        c.updateDebt(1000.01);
        assertFalse(c.checkSolvency());
    }

    @Test // TC-02
    void notSolventWhenBlacklisted() {
        Client c = newClient();
        c.setFidoX(1000);
        c.setBlacklisted(true);
        assertFalse(c.checkSolvency());
    }

    @Test
    void updateDebtAccumulates() {
        Client c = newClient();
        c.updateDebt(100);
        c.updateDebt(50.5);
        assertEquals(150.5, c.getCurrDebt(), 0.0001);
    }

    @Test
    void newClientDefaultsToOtherPaymentMethod() {
        assertEquals(PMethod.OTHER, newClient().getPaymentPreference());
    }
}
