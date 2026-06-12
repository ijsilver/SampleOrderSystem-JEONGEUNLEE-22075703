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
import java.util.Optional;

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
            Optional<Sample> sampleOpt = sampleRepository.findById(order.getSampleId());
            if (sampleOpt.isPresent()) {
                Sample sample = sampleOpt.get();
                int timePerUnit   = sample.getProductionTime();
                int remaining     = order.getProductionQuantity() - order.getProducedQuantity();
                int remainMinutes = remaining * timePerUnit;
                long elapsedMinutes = order.getProductionStartedAt() != null
                        ? Duration.between(order.getProductionStartedAt(), now).toMinutes()
                        : 0;
                view.showProductionOrder(i + 1, order, sample.getYield(),
                        timePerUnit, remainMinutes, elapsedMinutes);
            } else {
                view.showProductionOrder(i + 1, order, 0, 0, 0, 0);
            }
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
        Optional<Sample> sampleOpt = sampleRepository.findById(order.getSampleId());
        if (sampleOpt.isPresent()) {
            Sample sample = sampleOpt.get();
            int productionQty = order.getProductionQuantity();
            int goodUnits = (int) Math.floor(productionQty * sample.getYield());
            sample.setStock(sample.getStock() + goodUnits - order.getQuantity());
            sampleRepository.update(sample.getId(), sample);
            order.setProducedQuantity(productionQty);
            order.setStatus(OrderStatus.CONFIRMED);
            orderRepository.update(order.getId(), order);
            view.showMessage(String.format(
                    "생산 완료: 주문ID=%d | 생산 %d개 → 양품 %d개 | 주문 %d개 확정",
                    order.getId(), productionQty, goodUnits, order.getQuantity()));
            return;
        }
        order.setProducedQuantity(order.getProductionQuantity());
        order.setStatus(OrderStatus.CONFIRMED);
        orderRepository.update(order.getId(), order);
        view.showMessage("생산 완료: 주문ID=" + order.getId());
    }
}
