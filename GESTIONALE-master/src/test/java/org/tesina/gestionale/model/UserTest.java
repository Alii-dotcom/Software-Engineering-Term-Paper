package org.tesina.gestionale.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void setEmailChangesEmail() {
        User u = new User("A", "B", "ab", "hash", "old@x.com", Role.SALES_OPERATOR);
        u.setEmail("new@x.com");
        assertEquals("new@x.com", u.getEmail());
    }

    @Test
    void roleIsStored() {
        User u = new User("A", "B", "ab", "hash", "a@x.com", Role.ADMIN);
        assertEquals(Role.ADMIN, u.getRole());
    }

    @Test
    void salesOperatorPermissions() {
        assertTrue(Role.SALES_OPERATOR.canPlaceOrders());
        assertFalse(Role.SALES_OPERATOR.canEditWarehouse());
        assertFalse(Role.SALES_OPERATOR.canAdminister());
    }

    @Test
    void warehouseManagerPermissions() {
        assertTrue(Role.WAREHOUSE_MANAGER.canEditWarehouse());
        assertFalse(Role.WAREHOUSE_MANAGER.canPlaceOrders());
        assertFalse(Role.WAREHOUSE_MANAGER.canAdminister());
    }

    @Test
    void adminHasAllPermissions() {
        assertTrue(Role.ADMIN.canPlaceOrders());
        assertTrue(Role.ADMIN.canEditWarehouse());
        assertTrue(Role.ADMIN.canAdminister());
    }

    @Test
    void rolesHaveReadableNames() {
        assertEquals("Operatore vendite", Role.SALES_OPERATOR.getLabel());
        assertEquals("Addetto di magazzino", Role.WAREHOUSE_MANAGER.getLabel());
        assertEquals("Amministratore", Role.ADMIN.getLabel());
    }
}
