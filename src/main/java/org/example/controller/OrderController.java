package org.example.controller;

import org.example.model.Order;
import org.example.model.OrderStatus;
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

    public void placeOrder(Long sampleId, String customerName, int quantity) {
        if (quantity <= 0) {
            view.showError("수량은 1 이상이어야 합니다.");
            return;
        }
        if (customerName == null || customerName.isBlank()) {
            view.showError("고객명은 비울 수 없습니다.");
            return;
        }
        if (sampleRepository.findById(sampleId).orElse(null) == null) {
            view.showError("존재하지 않는 시료 ID입니다: " + sampleId);
            return;
        }
        orderRepository.save(new Order(sampleId, customerName, quantity));
        view.showMessage("주문 접수 완료: 시료ID=" + sampleId + ", 고객=" + customerName + ", 수량=" + quantity);
    }

    public void listOrders() {
        view.showAllOrders(orderRepository.findAll());
    }

    public void confirmOrder(Long orderId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            view.showError("존재하지 않는 주문입니다: " + orderId);
            return;
        }
        if (order.getStatus() != OrderStatus.RESERVED) {
            view.showError("RESERVED 상태의 주문만 확정할 수 있습니다.");
            return;
        }
        Sample sample = sampleRepository.findById(order.getSampleId()).orElse(null);
        if (sample == null) {
            view.showError("시료 정보를 찾을 수 없습니다: sampleId=" + order.getSampleId());
            return;
        }
        if (sample.getStock() >= order.getQuantity()) {
            confirmWithStock(order, sample);
        } else {
            confirmWithProduction(order, sample);
        }
        orderRepository.update(orderId, order);
    }

    private void confirmWithStock(Order order, Sample sample) {
        sample.setStock(sample.getStock() - order.getQuantity());
        sampleRepository.update(sample.getId(), sample);
        order.setStatus(OrderStatus.CONFIRMED);
        view.showMessage("주문 확정 완료: " + order.getId());
    }

    private void confirmWithProduction(Order order, Sample sample) {
        int shortage = order.getQuantity() - sample.getStock();
        int productionQty = (int) Math.ceil(shortage / sample.getYield());
        order.setRequiredProductionQty(productionQty);
        order.setStatus(OrderStatus.PRODUCING);
        view.showMessage("재고 부족 — 생산 등록: " + order.getId() + " (생산수량=" + productionQty + ")");
    }

    public void cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            view.showError("존재하지 않는 주문입니다: " + orderId);
            return;
        }
        if (order.getStatus() != OrderStatus.RESERVED) {
            view.showError("RESERVED 상태의 주문만 취소할 수 있습니다.");
            return;
        }
        order.setStatus(OrderStatus.REJECTED);
        orderRepository.update(orderId, order);
        view.showMessage("주문 취소 완료: " + orderId);
    }
}
