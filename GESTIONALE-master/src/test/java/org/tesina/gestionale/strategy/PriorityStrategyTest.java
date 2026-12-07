package org.tesina.gestionale.strategy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PriorityStrategyTest {
    private final PriorityStrategy standard = new StandardPriorityStrategy();
    private final PriorityStrategy blacklisted = new BlacklistedPriorityStrategy();

    @Test
    void nonUrgentOrderHasPriorityOne() {
        assertEquals(1.0, standard.calculateS(5, false), 0.0001);
    }

    @Test
    void urgentOrderGetsBoostK() {
        assertEquals(6.0, standard.calculateS(5, true), 0.0001);
    }

    @Test // TC-02 / TC-03: S = 0
    void blacklistedClientAlwaysGetsZero() {
        assertEquals(0.0, blacklisted.calculateS(5, true), 0.0001);
        assertEquals(0.0, blacklisted.calculateS(5, false), 0.0001);
    }

    @Test
    void strategyIsChosenFromSolvency() {
        assertEquals(2.0, PriorityStrategy.forSolvency(true).calculateS(1, true), 0.0001);
        assertEquals(0.0, PriorityStrategy.forSolvency(false).calculateS(1, true), 0.0001);
    }
}
