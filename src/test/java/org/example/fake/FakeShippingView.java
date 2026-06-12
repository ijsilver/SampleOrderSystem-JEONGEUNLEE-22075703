package org.example.fake;

import org.example.model.Order;
import org.example.view.ShippingView;

import java.util.ArrayList;
import java.util.List;

public class FakeShippingView extends ShippingView {

    public final List<String> messages = new ArrayList<>();
    public final List<String> errors = new ArrayList<>();
    public final List<Order> shownOrders = new ArrayList<>();

    @Override
    public void showConfirmedOrder(Order order) {
        shownOrders.add(order);
    }

    @Override
    public void showConfirmedOrders(List<Order> orders) {
        if (orders.isEmpty()) {
            showMessage("출하 대기 주문 없음");
            return;
        }
        orders.forEach(this::showConfirmedOrder);
    }

    @Override
    public void showMessage(String message) {
        messages.add(message);
    }

    @Override
    public void showError(String error) {
        errors.add(error);
    }

    public boolean hasError() {
        return !errors.isEmpty();
    }
}