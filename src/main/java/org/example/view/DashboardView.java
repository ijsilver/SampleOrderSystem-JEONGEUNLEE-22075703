package org.example.view;

import org.example.model.OrderStatus;
import org.example.model.Sample;

import java.util.List;
import java.util.Map;

public class DashboardView {

    public static class InventoryEntry {
        public final Sample sample;
        public final int activeOrderQty;
        public final String stockStatus;

        public InventoryEntry(Sample sample, int activeOrderQty, String stockStatus) {
            this.sample = sample;
            this.activeOrderQty = activeOrderQty;
            this.stockStatus = stockStatus;
        }
    }

    public void showOrderSummary(Map<OrderStatus, Long> counts) {
        System.out.println("  [ 주문 현황 ]");
        System.out.printf("  RESERVED=%d / CONFIRMED=%d / PRODUCING=%d / RELEASE=%d%n",
                counts.getOrDefault(OrderStatus.RESERVED, 0L),
                counts.getOrDefault(OrderStatus.CONFIRMED, 0L),
                counts.getOrDefault(OrderStatus.PRODUCING, 0L),
                counts.getOrDefault(OrderStatus.RELEASE, 0L));
    }

    public void showInventorySummary(List<InventoryEntry> entries) {
        System.out.println("  [ 재고 현황 ]");
        if (entries.isEmpty()) {
            System.out.println("  등록된 시료 없음");
            return;
        }
        entries.forEach(e -> System.out.printf(
                "  %s | 재고=%d, 활성주문=%d | [%s]%n",
                e.sample.getName(), e.sample.getStock(), e.activeOrderQty, e.stockStatus));
    }

    public void showMessage(String message) {
        System.out.println("  >> " + message);
    }

    public void showError(String error) {
        System.out.println("  [ERROR] " + error);
    }
}