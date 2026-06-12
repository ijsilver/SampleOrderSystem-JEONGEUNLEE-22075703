package org.example.controller;

import org.example.model.Order;
import org.example.model.Sample;
import org.example.repository.Repository;
import org.example.view.OrderView;

public class OrderController {

    private final Repository<Order, Long> orderRepository;
    private final Repository<Sample, Long> sampleRepository;
    private final OrderView view;

    public OrderController(
            Repository<Order, Long> orderRepository,
            Repository<Sample, Long> sampleRepository,
            OrderView view) {
        this.orderRepository = orderRepository;
        this.sampleRepository = sampleRepository;
        this.view = view;
    }

    public void placeOrder(Long sampleId, int quantity, String orderType) {
        if (quantity <= 0) {
            view.showError("수량은 1 이상이어야 합니다.");
            return;
        }
        if (orderType == null || orderType.isBlank()) {
            view.showError("주문 유형은 비울 수 없습니다.");
            return;
        }
        if (sampleRepository.findById(sampleId).isEmpty()) {
            view.showError("존재하지 않는 시료 ID입니다: " + sampleId);
            return;
        }
        orderRepository.save(new Order(sampleId, quantity, orderType));
        view.showMessage("주문 접수 완료: 시료ID=" + sampleId + ", 수량=" + quantity);
    }

    public void listOrders() {
        view.showAllOrders(orderRepository.findAll());
    }
}
