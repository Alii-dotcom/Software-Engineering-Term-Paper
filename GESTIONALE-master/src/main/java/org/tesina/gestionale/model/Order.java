package org.tesina.gestionale.model;

import org.tesina.gestionale.strategy.PriorityStrategy;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Order {
    /** Two-level priority queue: higher S first, then FIFO (oldest first). */
    public static final Comparator<Order> QUEUE_ORDER =
            Comparator.<Order>comparingDouble(Order::getPriorityS).reversed()
                    .thenComparing(Order::getCreatedAt)
                    .thenComparingLong(Order::getSeq);

    private String orderId;
    private long seq;
    private String createdAt;     // ISO date-time (stored as text: Gson cannot reflect on java.time)
    private String clientCode;
    private String username;      // who placed the order
    private boolean urgent;
    private ShippingZone zone;
    private PMethod paymentUsed;
    private double priorityS;
    private OrderStatus status;
    private String shippingDate;  // ISO date
    private String notes;
    private List<OrderLine> lines;

    public Order(long seq, Client client, String username, boolean urgent, PMethod paymentUsed,
                 LocalDate shippingDate, String notes, List<OrderLine> lines) {
        this.seq = seq;
        this.orderId = "O" + seq;
        this.createdAt = LocalDateTime.now().toString();
        this.clientCode = client.getClientCode();
        this.username = username;
        this.urgent = urgent;
        this.zone = ShippingZone.fromCountry(client.getState());
        this.paymentUsed = paymentUsed;
        this.status = OrderStatus.WAITING_STOCK;
        this.shippingDate = (shippingDate == null) ? null : shippingDate.toString();
        this.notes = (notes == null) ? "" : notes.trim();
        this.lines = new ArrayList<>(lines);
    }

    /** Strategy pattern: S is computed by the strategy chosen from the client's solvency. */
    public void applyPriority(PriorityStrategy strategy, double k) {
        this.priorityS = strategy.calculateS(k, urgent);
    }

    /** Total quantity per product code (duplicate lines are merged). */
    public Map<String, Integer> requiredQuantities() {
        Map<String, Integer> needs = new LinkedHashMap<>();
        for (OrderLine line : lines) {
            needs.merge(line.getProductCode(), line.getQuantity(), Integer::sum);
        }
        return needs;
    }

    public double getTotalPrice() {
        return lines.stream().mapToDouble(OrderLine::getSubtotal).sum();
    }

    public double getTotalWeight() {
        return lines.stream().mapToDouble(OrderLine::getTotalWeight).sum();
    }

    public String getOrderId() { return orderId; }
    public long getSeq() { return seq; }
    public LocalDateTime getCreatedAt() { return LocalDateTime.parse(createdAt); }
    public String getClientCode() { return clientCode; }
    public String getUsername() { return username; }
    public boolean isUrgent() { return urgent; }
    public ShippingZone getZone() { return zone; }
    public PMethod getPaymentUsed() { return paymentUsed; }
    public double getPriorityS() { return priorityS; }
    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }
    public LocalDate getShippingDate() { return shippingDate == null ? null : LocalDate.parse(shippingDate); }
    public String getNotes() { return notes; }
    public List<OrderLine> getLines() { return Collections.unmodifiableList(lines); }
}