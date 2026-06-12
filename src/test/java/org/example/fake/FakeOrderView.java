package org.example.fake;

import org.example.model.Order;
import org.example.view.OrderView;

import java.util.ArrayList;
import java.util.List;

public class FakeOrderView extends OrderView {

    public final List<String> messages = new ArrayList<>();
    public final List<String> errors = new ArrayList<>();

    @Override
    public void showMessage(String message) {
        messages.add(message);
    }

    @Override
    public void showError(String error) {
        errors.add(error);
    }

    @Override
    public void showOrder(Order order) {
        messages.add(order.toString());
    }

    @Override
    public void showAllOrders(List<Order> orders) {
        if (orders.isEmpty()) {
            showMessage("접수된 주문 없음");
            return;
        }
        orders.forEach(this::showOrder);
    }

    public boolean hasError() {
        return !errors.isEmpty();
    }
}
