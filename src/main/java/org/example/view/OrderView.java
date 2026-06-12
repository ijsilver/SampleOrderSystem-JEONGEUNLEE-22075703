package org.example.view;

import org.example.model.Order;

import java.util.List;

public class OrderView {

    public void showOrder(Order order) {
        System.out.printf("  [%d] 시료ID=%d, 수량=%d, 유형=%s, 상태=%s%n",
                order.getId(), order.getSampleId(), order.getQuantity(),
                order.getOrderType(), order.getStatus());
    }

    public void showAllOrders(List<Order> orders) {
        if (orders.isEmpty()) {
            showMessage("접수된 주문 없음");
            return;
        }
        orders.forEach(this::showOrder);
    }

    public void showMessage(String message) {
        System.out.println("  >> " + message);
    }

    public void showError(String error) {
        System.out.println("  [ERROR] " + error);
    }
}
