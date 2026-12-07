package org.tesina.gestionale.service;

import org.tesina.gestionale.model.Client;
import org.tesina.gestionale.model.Order;
import org.tesina.gestionale.model.OrderLine;
import org.tesina.gestionale.model.OrderStatus;
import org.tesina.gestionale.model.PMethod;
import org.tesina.gestionale.model.Product;
import org.tesina.gestionale.model.User;
import org.tesina.gestionale.model.Warehouse;
import org.tesina.gestionale.strategy.PriorityStrategy;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrderService {
    private static OrderService instance;
    private final OrderRepository repository;

    private OrderService() {
        this.repository = new JsonOrderRepository();
    }

    public static synchronized OrderService getInstance() {
        if (instance == null) {
            instance = new OrderService();
        }
        return instance;
    }

    /**
     * Places an order: it enters the queue and the queue is processed, so the returned order
     * is already CONFIRMED, SUSPENDED or still WAITING_STOCK.
     */
    public synchronized Order placeOrder(Client client, User user, List<OrderLine> lines, boolean urgent,
                                         PMethod payment, LocalDate shippingDate, String notes) {
        if (user == null || !user.getRole().canPlaceOrders()) {
            throw new IllegalStateException("Accesso negato: questo ruolo non può inserire ordini");
        }
        if (client == null) {
            throw new IllegalArgumentException("Seleziona un cliente");
        }
        if (lines == null || lines.isEmpty()) {
            throw new IllegalArgumentException("L'ordine non contiene prodotti");
        }
        if (shippingDate == null) {
            throw new IllegalArgumentException("Seleziona la data di spedizione");
        }
        if (shippingDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La data di spedizione non può essere nel passato");
        }

        Warehouse warehouse = Warehouse.getInstance();
        List<OrderLine> checked = new ArrayList<>();
        for (OrderLine line : lines) {
            Product p = warehouse.getProduct(line.getProductCode());
            if (p == null) {
                throw new IllegalArgumentException("Prodotto non trovato: " + line.getProductCode());
            }
            if (p.isDiscontinued()) {
                throw new IllegalArgumentException("Il prodotto \"" + p.getName() + "\" è fuori produzione");
            }
            if (line.getQuantity() <= 0) {
                throw new IllegalArgumentException("Quantità non valida per \"" + p.getName() + "\"");
            }
            checked.add(new OrderLine(p.getCod_p(), p.getName(), p.getPrice(), p.getWeight(), line.getQuantity()));
        }

        Order order = new Order(repository.nextSequence(), client, user.getUsername(), urgent,
                payment == null ? PMethod.OTHER : payment, shippingDate, notes, checked);
        order.applyPriority(PriorityStrategy.forSolvency(client.checkSolvency()),
                SettingsService.getInstance().getK());

        repository.save(order);   // saved as WAITING_STOCK: the queue decides who gets the stock
        processQueue();
        return order;
    }

    /**
     * Serves the waiting orders with the current stock (priority S, then FIFO).
     * Call it after every stock change. Returns the orders that were fulfilled.
     */
    public synchronized List<Order> processQueue() {
        Warehouse warehouse = Warehouse.getInstance();
        ClientManager clients = ClientManager.getInstance();
        double k = SettingsService.getInstance().getK();

        List<Order> waiting = repository.findAll().stream()
                .filter(o -> o.getStatus() == OrderStatus.WAITING_STOCK)
                .toList();
        if (waiting.isEmpty()) return List.of();

        // Solvency may have changed since the order was placed: recompute S
        for (Order o : waiting) {
            Client c = clients.getClient(o.getClientCode());
            o.applyPriority(PriorityStrategy.forSolvency(c != null && c.checkSolvency()), k);
        }

        Map<String, Integer> stock = new HashMap<>();
        for (Product p : warehouse.getAllProducts()) {
            stock.put(p.getCod_p(), p.getQuantityD());
        }

        List<Order> fulfilled = AllocationService.allocate(waiting, stock);

        boolean debtChanged = false;
        for (Order o : fulfilled) {
            boolean solvent = o.getPriorityS() > 0;
            // Stock is reserved in both cases (state diagram); an insolvent client is suspended
            o.setStatus(solvent ? OrderStatus.CONFIRMED : OrderStatus.SUSPENDED);
            if (solvent) {
                Client c = clients.getClient(o.getClientCode());
                if (c != null) {
                    c.updateDebt(o.getTotalPrice());
                    debtChanged = true;
                }
            }
        }

        if (!fulfilled.isEmpty()) {
            for (Product p : warehouse.getAllProducts()) {
                p.setQuantityD(stock.get(p.getCod_p()));
            }
            warehouse.save();
            if (debtChanged) {
                clients.save();
            }
        }
        repository.saveAll(waiting);   // statuses and priorities
        return fulfilled;
    }

    public List<Order> getOrdersForClient(String clientCode) {
        return repository.findByClient(clientCode).stream()
                .sorted(Comparator.comparingLong(Order::getSeq).reversed())   // newest first
                .toList();
    }

    public boolean hasWaitingOrdersFor(String productCode) {
        return repository.findAll().stream()
                .filter(o -> o.getStatus() == OrderStatus.WAITING_STOCK)
                .anyMatch(o -> o.requiredQuantities().containsKey(productCode));
    }
}