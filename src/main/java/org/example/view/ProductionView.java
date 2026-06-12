package org.example.view;

import org.example.model.Order;

import java.util.List;

public class ProductionView {

    public void showProductionOrder(int seq, Order order, double yield,
                                    int timePerUnit, int remainMinutes, long elapsedMinutes) {
        System.out.printf("  %d. 주문ID=%-3d 시료ID=%d, 고객=%s, 주문수량=%d개 | 현재 생산량: %d개%n",
                seq, order.getId(), order.getSampleId(), order.getCustomerName(),
                order.getQuantity(), order.getProducedQuantity());
        System.out.printf("     수율: %.0f%% | 개당 생산시간: %d분 | 경과: %d분 | 남은시간: %d분%n",
                yield * 100, timePerUnit, elapsedMinutes, remainMinutes);
    }

    public void showProductionQueue(List<Order> orders) {
        if (orders.isEmpty()) {
            showMessage("생산 중인 주문 없음");
            return;
        }
        for (int i = 0; i < orders.size(); i++) {
            showProductionOrder(i + 1, orders.get(i), 0, 0, 0, 0);
        }
    }

    public void showMessage(String message) {
        System.out.println("  >> " + message);
    }

    public void showError(String error) {
        System.out.println("  [ERROR] " + error);
    }
}
