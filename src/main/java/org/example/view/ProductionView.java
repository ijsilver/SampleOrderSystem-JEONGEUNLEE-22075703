package org.example.view;

import org.example.model.Order;

import java.util.List;

public class ProductionView {

    public void showProductionOrder(Order order, int requiredQty, int estimatedMinutes) {
        System.out.printf("  [%d] 시료ID=%d, 주문수량=%d, 필요생산=%d, 예상시간=%d분%n",
                order.getId(), order.getSampleId(), order.getQuantity(),
                requiredQty, estimatedMinutes);
    }

    public void showProductionQueue(List<Order> orders) {
        if (orders.isEmpty()) {
            showMessage("생산 중인 주문 없음");
            return;
        }
        orders.forEach(o -> showProductionOrder(o, 0, 0));
    }

    public void showMessage(String message) {
        System.out.println("  >> " + message);
    }

    public void showError(String error) {
        System.out.println("  [ERROR] " + error);
    }
}
