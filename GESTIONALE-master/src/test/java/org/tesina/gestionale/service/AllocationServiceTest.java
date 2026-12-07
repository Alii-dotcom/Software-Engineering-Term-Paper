package org.tesina.gestionale.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.tesina.gestionale.model.Client;
import org.tesina.gestionale.model.Order;
import org.tesina.gestionale.model.OrderLine;
import org.tesina.gestionale.model.PMethod;
import org.tesina.gestionale.strategy.PriorityStrategy;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AllocationServiceTest {
    private Client client;
    private Map<String, Integer> stock;

    @BeforeEach
    void setUp() {
        client = new Client("Client1", "Via Roma 1", "Roma", "Lazio", "IT", "00100",
                "11223344556", "IT0000000000999999999955555");
        client.setClientCode("C1000");
        stock = new HashMap<>();
    }

    private Order order(long seq, boolean urgent, boolean solvent, String code, int qty) {
        Order o = new Order(seq, client, "tester", urgent, PMethod.OTHER, LocalDate.now().plusDays(3), "",
                List.of(new OrderLine(code, "Item " + code, 1.0, 1.0, qty)));
        o.applyPriority(PriorityStrategy.forSolvency(solvent), 1.0);
        return o;
    }

    @Test // TC-01
    void orderIsFulfilledWhenStockIsAvailable() {
        stock.put("P1", 10);
        Order o = order(1, false, true, "P1", 4);

        assertEquals(List.of(o), AllocationService.allocate(List.of(o), stock));
        assertEquals(6, stock.get("P1"));
    }

    @Test // TC-04
    void orderWaitsWhenStockIsNotEnough() {
        stock.put("P1", 3);
        Order o = order(1, false, true, "P1", 4);

        assertTrue(AllocationService.allocate(List.of(o), stock).isEmpty());
        assertEquals(3, stock.get("P1"));
    }

    @Test // TC-04: product missing from stock
    void orderForUnknownProductWaits() {
        Order o = order(1, false, true, "P9", 1);
        assertTrue(AllocationService.allocate(List.of(o), stock).isEmpty());
    }

    @Test
    void urgentOrderIsServedBeforeNormalOne() {
        stock.put("P1", 10);
        Order normal = order(1, false, true, "P1", 10);
        Order urgent = order(2, true, true, "P1", 10);

        List<Order> fulfilled = AllocationService.allocate(List.of(normal, urgent), stock);

        assertEquals(List.of(urgent), fulfilled);
        assertEquals(0, stock.get("P1"));
    }

    @Test
    void samePriorityIsServedFifo() {
        stock.put("P1", 10);
        Order first = order(1, false, true, "P1", 10);
        Order second = order(2, false, true, "P1", 10);

        assertEquals(List.of(first), AllocationService.allocate(List.of(second, first), stock));
    }

    @Test
    void blacklistedClientIsServedLast() {
        stock.put("P1", 10);
        Order blacklisted = order(1, true, false, "P1", 10);   // S = 0, even if urgent and older
        Order normal = order(2, false, true, "P1", 10);

        assertEquals(List.of(normal), AllocationService.allocate(List.of(blacklisted, normal), stock));
    }

    @Test
    void blacklistedClientIsServedWhenStockIsEnoughForEveryone() {
        stock.put("P1", 20);
        Order blacklisted = order(1, false, false, "P1", 10);
        Order normal = order(2, false, true, "P1", 10);

        assertEquals(List.of(normal, blacklisted),
                AllocationService.allocate(List.of(blacklisted, normal), stock));
    }

    @Test
    void unfulfillableHighPriorityOrderBlocksLowerOnes() {
        stock.put("P1", 10);
        Order bigUrgent = order(1, true, true, "P1", 20);      // cannot be served
        Order small = order(2, false, true, "P1", 5);          // would fit, but must not jump the queue

        assertTrue(AllocationService.allocate(List.of(bigUrgent, small), stock).isEmpty());
        assertEquals(10, stock.get("P1"));
    }

    @Test
    void ordersOnDifferentProductsDoNotBlockEachOther() {
        stock.put("P1", 10);
        stock.put("P2", 5);
        Order needsP1 = order(1, true, true, "P1", 20);        // cannot be served
        Order needsP2 = order(2, false, true, "P2", 5);

        assertEquals(List.of(needsP2), AllocationService.allocate(List.of(needsP1, needsP2), stock));
        assertEquals(0, stock.get("P2"));
    }

    @Test
    void duplicateLinesOfTheSameProductAreMerged() {
        stock.put("P1", 10);
        Order o = new Order(1, client, "tester", false, PMethod.OTHER, LocalDate.now().plusDays(3), "",
                List.of(new OrderLine("P1", "Item", 1.0, 1.0, 6), new OrderLine("P1", "Item", 1.0, 1.0, 6)));
        o.applyPriority(PriorityStrategy.forSolvency(true), 1.0);

        assertTrue(AllocationService.allocate(List.of(o), stock).isEmpty());   // needs 12, only 10
    }

    @Test
    void emptyQueueChangesNothing() {
        stock.put("P1", 10);
        assertTrue(AllocationService.allocate(List.of(), stock).isEmpty());
        assertEquals(10, stock.get("P1"));
    }
}
