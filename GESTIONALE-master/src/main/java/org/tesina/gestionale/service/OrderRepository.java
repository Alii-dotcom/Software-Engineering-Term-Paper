package org.tesina.gestionale.service;

import org.tesina.gestionale.model.Order;

import java.util.Collection;
import java.util.List;

public interface OrderRepository {
    List<Order> findAll();
    List<Order> findByClient(String clientCode);
    void save(Order order);                 // insert or update
    void saveAll(Collection<Order> orders);
    long nextSequence();
}