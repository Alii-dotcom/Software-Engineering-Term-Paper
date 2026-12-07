package org.tesina.gestionale.model;

public enum OrderStatus {
    WAITING_STOCK("In coda (merce non disponibile)"),
    SUSPENDED("Sospeso (cliente non solvibile)"),
    CONFIRMED("Confermato");

    private final String label;

    OrderStatus(String label) { this.label = label; }

    public String getLabel() { return label; }

    @Override
    public String toString() { return label; }
}