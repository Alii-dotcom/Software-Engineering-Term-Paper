package org.tesina.gestionale.model;

public enum Role {
    SALES_OPERATOR("Operatore vendite"),
    WAREHOUSE_MANAGER("Addetto di magazzino"),
    ADMIN("Amministratore");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() { return label; }

    /** Paper: the Admin inherits the permissions of the other roles. */
    public boolean canPlaceOrders()   { return this == SALES_OPERATOR || this == ADMIN; }
    public boolean canEditWarehouse() { return this == WAREHOUSE_MANAGER || this == ADMIN; }
    public boolean canAdminister()    { return this == ADMIN; }

    @Override
    public String toString() { return label; }
}