package org.tesina.gestionale.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.tesina.gestionale.strategy.PriorityStrategy;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class OrderTest {
    private Client client;

    @BeforeEach
    void setUp() {
        client = new Client("Client1", "Rue de France", "Cannes", "-", "FR", "", "11223344556",
                "FR0000000000999999999955555");
        client.setClientCode("C1000");
    }

    private Order order(long seq, boolean urgent, OrderLine... lines) {
        return new Order(seq, client, "tester", urgent, PMethod.OTHER,
                LocalDate.now().plusDays(3), "  nota  ", List.of(lines));
    }

    @Test
    void newOrderWaitsForStock() {
        assertEquals(OrderStatus.WAITING_STOCK, order(1000, false, new OrderLine("1", "A", 3.0, 1.0, 2)).getStatus());
    }

    @Test
    void orderIdComesFromSequence() {
        assertEquals("O1005", order(1005, false, new OrderLine("1", "A", 3.0, 1.0, 2)).getOrderId());
    }

    @Test
    void totalsAreComputedFromLines() {
        Order o = order(1, false,
                new OrderLine("1", "A", 3.0, 1.3, 10),
                new OrderLine("2", "B", 4.0, 1.7, 5));
        assertEquals(50.0, o.getTotalPrice(), 0.0001);          // 30 + 20
        assertEquals(21.5, o.getTotalWeight(), 0.0001);         // 13 + 8.5
    }

    @Test
    void zoneIsDerivedFromClientCountry() {
        assertEquals(ShippingZone.EU, order(1, false, new OrderLine("1", "A", 1, 1, 1)).getZone());
    }

    @Test
    void notesAreTrimmed() {
        assertEquals("nota", order(1, false, new OrderLine("1", "A", 1, 1, 1)).getNotes());
    }

    @Test
    void duplicateLinesAreMergedInRequiredQuantities() {
        Order o = order(1, false,
                new OrderLine("1", "A", 3.0, 1.0, 4),
                new OrderLine("1", "A", 3.0, 1.0, 6),
                new OrderLine("2", "B", 4.0, 1.0, 1));
        Map<String, Integer> needs = o.requiredQuantities();
        assertEquals(10, needs.get("1"));
        assertEquals(1, needs.get("2"));
    }

    @Test
    void urgentOrderOfSolventClientGetsBoost() {
        Order o = order(1, true, new OrderLine("1", "A", 1, 1, 1));
        o.applyPriority(PriorityStrategy.forSolvency(true), 3.0);
        assertEquals(4.0, o.getPriorityS(), 0.0001);
    }

    @Test
    void insolventClientGetsZeroEvenIfUrgent() {
        Order o = order(1, true, new OrderLine("1", "A", 1, 1, 1));
        o.applyPriority(PriorityStrategy.forSolvency(false), 3.0);
        assertEquals(0.0, o.getPriorityS(), 0.0001);
    }

    @Test
    void queueOrderPutsHigherPriorityFirstThenOlderFirst() {
        Order normalOld = order(1, false, new OrderLine("1", "A", 1, 1, 1));
        Order normalNew = order(2, false, new OrderLine("1", "A", 1, 1, 1));
        Order urgent = order(3, true, new OrderLine("1", "A", 1, 1, 1));
        for (Order o : List.of(normalOld, normalNew, urgent)) {
            o.applyPriority(PriorityStrategy.forSolvency(true), 1.0);
        }
        List<Order> sorted = new java.util.ArrayList<>(List.of(normalNew, urgent, normalOld));
        sorted.sort(Order.QUEUE_ORDER);
        assertEquals(List.of(urgent, normalOld, normalNew), sorted);
    }
}
