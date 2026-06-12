package org.example.controller;

import org.example.model.Order;
import org.example.model.OrderStatus;
import org.example.repository.Repository;
import org.example.view.ShippingView;

import java.util.List;

public class ShippingController {

    private final Repository<Order, Long> orderRepository;
    private final ShippingView view;

    public ShippingController(Repository<Order, Long> orderRepository, ShippingView view) {
        this.orderRepository = orderRepository;
        this.view = view;
    }

    public void listConfirmedOrders() {
        List<Order> confirmed = orderRepository.findAll().stream()
                .filter(o -> o.getStatus() == OrderStatus.CONFIRMED)
                .toList();
        view.showConfirmedOrders(confirmed);
    }

    public void shipOrder(Long orderId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            view.showError("존재하지 않는 주문입니다: " + orderId);
            return;
        }
        if (order.getStatus() != OrderStatus.CONFIRMED) {
            view.showError("CONFIRMED 상태의 주문만 출하할 수 있습니다.");
            return;
        }
        order.setStatus(OrderStatus.RELEASE);
        orderRepository.update(orderId, order);
        view.showMessage("출하 완료: 주문ID=" + orderId);
    }
}