package org.tesina.gestionale.service;

import org.tesina.gestionale.model.Order;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Two-level priority queue: orders are served by S (descending), then FIFO.
 * An order that cannot be fully served blocks its products for lower-priority orders,
 * so a small low-priority order can never jump ahead of an urgent one.
 */
public final class AllocationService {
    private AllocationService() {}

    /**
     * @param queue orders waiting for stock (priority S already set)
     * @param stock available quantity per product code; it is decremented for fulfilled orders
     * @return the orders that can be fulfilled, in the order they were served
     */
    public static List<Order> allocate(List<Order> queue, Map<String, Integer> stock) {
        List<Order> sorted = new ArrayList<>(queue);
        sorted.sort(Order.QUEUE_ORDER);

        Set<String> blocked = new HashSet<>();
        List<Order> fulfilled = new ArrayList<>();

        for (Order order : sorted) {
            Map<String, Integer> needs = order.requiredQuantities();
            boolean fits = needs.entrySet().stream().allMatch(e ->
                    !blocked.contains(e.getKey()) && stock.getOrDefault(e.getKey(), 0) >= e.getValue());

            if (fits) {
                needs.forEach((code, qty) -> stock.merge(code, -qty, Integer::sum));
                fulfilled.add(order);
            } else {
                blocked.addAll(needs.keySet());
            }
        }
        return fulfilled;
    }
}