package org.tesina.gestionale.strategy;

/** Insolvent / blacklisted clients always get S = 0. */
public class BlacklistedPriorityStrategy implements PriorityStrategy {
    @Override
    public double calculateS(double k, boolean isUrgent) {
        return 0;
    }
}