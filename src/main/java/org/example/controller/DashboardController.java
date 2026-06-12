package org.example.controller;

import org.example.model.Order;
import org.example.model.OrderStatus;
import org.example.model.Sample;
import org.example.repository.Repository;
import org.example.view.DashboardView;
import org.example.view.DashboardView.InventoryEntry;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class DashboardController {

    private final Repository<Order, Long> orderRepository;
    private final Repository<Sample, Long> sampleRepository;
    private final DashboardView view;

    public DashboardController(
            Repository<Order, Long> orderRepository,
            Repository<Sample, Long> sampleRepository,
            DashboardView view) {
        this.orderRepository = orderRepository;
        this.sampleRepository = sampleRepository;
        this.view = view;
    }

    public void showOrderSummary() {
        Map<OrderStatus, Long> counts = new EnumMap<>(OrderStatus.class);
        for (OrderStatus status : new OrderStatus[]{
                OrderStatus.RESERVED, OrderStatus.CONFIRMED,
                OrderStatus.PRODUCING, OrderStatus.RELEASE}) {
            counts.put(status, 0L);
        }
        orderRepository.findAll().stream()
                .filter(o -> o.getStatus() != OrderStatus.REJECTED)
                .forEach(o -> counts.merge(o.getStatus(), 1L, Long::sum));
        view.showOrderSummary(counts);
    }

    public void showInventorySummary() {
        List<Order> orders = orderRepository.findAll();
        List<InventoryEntry> entries = sampleRepository.findAll().stream()
                .map(sample -> {
                    int activeQty = orders.stream()
                            .filter(o -> o.getSampleId().equals(sample.getId()))
                            .filter(o -> o.getStatus() == OrderStatus.RESERVED
                                    || o.getStatus() == OrderStatus.PRODUCING)
                            .mapToInt(Order::getQuantity)
                            .sum();
                    String status = stockStatus(sample.getStock(), activeQty);
                    return new InventoryEntry(sample, activeQty, status);
                })
                .toList();
        view.showInventorySummary(entries);
    }

    private String stockStatus(int stock, int activeQty) {
        if (stock == 0) return "재고0";
        if (stock < activeQty) return "부족";
        return "여유";
    }
}