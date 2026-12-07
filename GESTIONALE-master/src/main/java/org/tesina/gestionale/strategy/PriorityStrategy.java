package org.tesina.gestionale.strategy;

/** Strategy pattern: how the fulfilment priority S is calculated. */
public interface PriorityStrategy {
    double calculateS(double k, boolean isUrgent);

    static PriorityStrategy forSolvency(boolean solvent) {
        return solvent ? new StandardPriorityStrategy() : new BlacklistedPriorityStrategy();
    }
}