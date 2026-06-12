package org.example.fake;

import org.example.model.Order;
import org.example.view.ProductionView;

import java.util.ArrayList;
import java.util.List;

public class FakeProductionView extends ProductionView {

    public final List<String> messages = new ArrayList<>();
    public final List<String> errors = new ArrayList<>();
    public final List<Order> shownOrders = new ArrayList<>();

    @Override
    public void showProductionOrder(Order order, int requiredQty, int estimatedMinutes) {
        shownOrders.add(order);
        messages.add(order.toString());
    }

    @Override
    public void showProductionQueue(List<Order> orders) {
        if (orders.isEmpty()) {
            showMessage("생산 중인 주문 없음");
            return;
        }
        orders.forEach(o -> showProductionOrder(o, 0, 0));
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
