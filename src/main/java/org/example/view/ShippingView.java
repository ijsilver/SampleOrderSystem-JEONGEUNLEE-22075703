package org.example.view;

import org.example.model.Order;

import java.util.List;

public class ShippingView {

    public void showConfirmedOrder(int seq, Order order) {
        System.out.printf("  %d. 주문ID=%-3d 시료ID=%d, 고객=%s, 주문수량=%d개%n",
                seq, order.getId(), order.getSampleId(), order.getCustomerName(), order.getQuantity());
    }

    public void showConfirmedOrders(List<Order> orders) {
        if (orders.isEmpty()) {
            showMessage("출하 대기 주문 없음");
            return;
        }
        for (int i = 0; i < orders.size(); i++) {
            showConfirmedOrder(i + 1, orders.get(i));
        }
    }

    public void showMessage(String message) {
        System.out.println("  >> " + message);
    }

    public void showError(String error) {
        System.out.println("  [ERROR] " + error);
    }
}