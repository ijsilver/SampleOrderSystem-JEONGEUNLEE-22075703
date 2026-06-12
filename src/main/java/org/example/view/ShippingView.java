package org.example.view;

import org.example.model.Order;

import java.util.List;

public class ShippingView {

    public void showConfirmedOrder(Order order) {
        System.out.printf("  [%d] 시료ID=%d, 고객=%s, 주문수량=%d%n",
                order.getId(), order.getSampleId(), order.getCustomerName(), order.getQuantity());
    }

    public void showConfirmedOrders(List<Order> orders) {
        if (orders.isEmpty()) {
            showMessage("출하 대기 주문 없음");
            return;
        }
        orders.forEach(this::showConfirmedOrder);
    }

    public void showMessage(String message) {
        System.out.println("  >> " + message);
    }

    public void showError(String error) {
        System.out.println("  [ERROR] " + error);
    }
}