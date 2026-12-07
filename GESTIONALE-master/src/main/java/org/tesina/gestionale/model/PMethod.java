package org.tesina.gestionale.model;

/** Payment method, as in the class diagram of the paper. */
public enum PMethod {
    THIRTY_SIXTY_NINETY("30-60-90 giorni"),
    ADVANCE_PAYMENT("Pagamento anticipato"),
    OTHER("Altro");

    private final String label;

    PMethod(String label) { this.label = label; }

    public String getLabel() { return label; }

    @Override
    public String toString() { return label; }
}