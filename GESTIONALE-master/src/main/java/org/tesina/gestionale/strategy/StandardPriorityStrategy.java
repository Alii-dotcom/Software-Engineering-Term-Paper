package org.tesina.gestionale.strategy;

/** S = 1 + K * U, with U = 1 if the order is urgent, 0 otherwise. */
public class StandardPriorityStrategy implements PriorityStrategy {
    @Override
    public double calculateS(double k, boolean isUrgent) {
        return 1 + k * (isUrgent ? 1 : 0);
    }
}