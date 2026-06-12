package org.example.view;

import org.example.model.Order;

import java.util.List;

public class OrderView extends BaseView {

    public void showOrder(Order order) {
        System.out.printf("  [%d] 시료ID=%d, 고객=%s, 수량=%d, 상태=%s%n",
                order.getId(), order.getSampleId(), order.getCustomerName(),
                order.getQuantity(), order.getStatus());
    }

    public void showAllOrders(List<Order> orders) {
        if (orders.isEmpty()) {
            showMessage("접수된 주문 없음");
            return;
        }
        orders.forEach(this::showOrder);
    }


}
