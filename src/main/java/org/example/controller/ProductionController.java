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
                int remaining     = order.getQuantity() - order.getProducedQuantity();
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

    public void completeProduction(Long orderId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            view.showError("존재하지 않는 주문입니다: " + orderId);
            return;
        }
        if (order.getStatus() != OrderStatus.PRODUCING) {
            view.showError("PRODUCING 상태의 주문만 생산할 수 있습니다.");
            return;
        }
        order.setProducedQuantity(order.getProducedQuantity() + 1);
        if (order.getProducedQuantity() >= order.getQuantity()) {
            order.setStatus(OrderStatus.CONFIRMED);
            orderRepository.update(orderId, order);
            view.showMessage("생산 완료: 주문ID=" + orderId
                    + " (" + order.getProducedQuantity() + "/" + order.getQuantity() + "개)");
        } else {
            orderRepository.update(orderId, order);
            view.showMessage("생산 중: 주문ID=" + orderId
                    + " (" + order.getProducedQuantity() + "/" + order.getQuantity() + "개)");
        }
    }
}
