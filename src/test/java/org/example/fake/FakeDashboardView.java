package org.example.fake;

import org.example.model.OrderStatus;
import org.example.view.DashboardView;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class FakeDashboardView extends DashboardView {

    public Map<OrderStatus, Long> lastOrderCounts;
    public final List<InventoryEntry> shownEntries = new ArrayList<>();
    public final List<String> messages = new ArrayList<>();
    public final List<String> errors = new ArrayList<>();

    @Override
    public void showOrderSummary(Map<OrderStatus, Long> counts) {
        this.lastOrderCounts = counts;
    }

    @Override
    public void showInventorySummary(List<InventoryEntry> entries) {
        shownEntries.addAll(entries);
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