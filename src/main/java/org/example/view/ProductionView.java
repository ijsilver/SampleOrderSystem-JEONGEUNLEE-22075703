package org.example.view;

import org.example.model.Order;

import java.util.List;

public class ProductionView {

    public void showProductionOrder(int seq, Order order) {
        System.out.printf("  %d. 주문ID=%-3d 시료ID=%d, 고객=%s, 주문수량=%d개 | 현재 생산량: %d개%n",
                seq, order.getId(), order.getSampleId(), order.getCustomerName(),
                order.getQuantity(), order.getProducedQuantity());
    }

    public void showProductionQueue(List<Order> orders) {
        if (orders.isEmpty()) {
            showMessage("생산 중인 주문 없음");
            return;
        }
        for (int i = 0; i < orders.size(); i++) {
            showProductionOrder(i + 1, orders.get(i));
        }
    }

    public void showMessage(String message) {
        System.out.println("  >> " + message);
    }

    public void showError(String error) {
        System.out.println("  [ERROR] " + error);
    }
}
