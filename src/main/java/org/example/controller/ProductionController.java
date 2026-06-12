package org.example.controller;

import org.example.model.Order;
import org.example.model.OrderStatus;
import org.example.model.Sample;
import org.example.repository.Repository;
import org.example.view.ProductionView;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

public class ProductionController {

    private final Repository<Order, Long> orderRepository;
    private final Repository<Sample, Long> sampleRepository;
    private final ProductionView view;

    public ProductionController(
            Repository<Order, Long> orderRepository,
            Repository<Sample, Long> sampleRepository,
            ProductionView view) {
        this.orderRepository = orderRepository;
        this.sampleRepository = sampleRepository;
        this.view = view;
    }

    public void listProductionQueue() {
        List<Order> queue = orderRepository.findAll().stream()
                .filter(o -> o.getStatus() == OrderStatus.PRODUCING)
                .sorted(Comparator.comparing(Order::getId))
                .toList();

        if (queue.isEmpty()) {
            view.showProductionQueue(queue);
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        for (int i = 0; i < queue.size(); i++) {
            Order order = queue.get(i);
            Sample sample = sampleRepository.findById(order.getSampleId()).orElse(null);
            if (sample == null) {
                view.showProductionOrder(i + 1, order, 0, 0, 0, 0, 0);
                continue;
            }
            int timePerUnit     = sample.getProductionTime();
            int remaining       = order.getRequiredProductionQty() - order.getCompletedProductionQty();
            int remainMinutes   = remaining * timePerUnit;
            int expectedGood    = (int) Math.floor(order.getRequiredProductionQty() * sample.getYield());
            long elapsedMinutes = order.getProductionStartedAt() != null
                    ? Duration.between(order.getProductionStartedAt(), now).toMinutes()
                    : 0;
            view.showProductionOrder(i + 1, order, sample.getYield(),
                    timePerUnit, remainMinutes, elapsedMinutes, expectedGood);
        }
    }

    public void completeProduction() {
        Order order = orderRepository.findAll().stream()
                .filter(o -> o.getStatus() == OrderStatus.PRODUCING)
                .min(Comparator.comparing(Order::getId))
                .orElse(null);
        if (order == null) {
            view.showError("생산 중인 주문이 없습니다.");
            return;
        }
        Sample sample = sampleRepository.findById(order.getSampleId()).orElse(null);
        if (sample == null) {
            view.showError("시료 정보를 찾을 수 없습니다: sampleId=" + order.getSampleId());
            return;
        }
        int productionQty = order.getRequiredProductionQty();
        int goodUnits = (int) Math.floor(productionQty * sample.getYield());
        sample.setStock(sample.getStock() + goodUnits - order.getQuantity());
        sampleRepository.update(sample.getId(), sample);
        order.setCompletedProductionQty(productionQty);
        order.setStatus(OrderStatus.CONFIRMED);
        orderRepository.update(order.getId(), order);
        view.showMessage(String.format(
                "생산 완료: 주문ID=%d | 생산 %d개 → 양품 %d개 | 주문 %d개 확정",
                order.getId(), productionQty, goodUnits, order.getQuantity()));
    }
}
