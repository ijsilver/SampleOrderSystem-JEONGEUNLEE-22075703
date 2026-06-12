package org.example.controller;

import org.example.fake.FakeDashboardView;
import org.example.repository.InMemoryRepository;
import org.example.model.Order;
import org.example.model.OrderStatus;
import org.example.model.Sample;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DashboardControllerTest {

    private InMemoryRepository<Order> orderRepo;
    private InMemoryRepository<Sample> sampleRepo;
    private FakeDashboardView view;
    private DashboardController controller;

    @BeforeEach
    void setUp() {
        orderRepo = new InMemoryRepository<>();
        sampleRepo = new InMemoryRepository<>();
        view = new FakeDashboardView();
        controller = new DashboardController(orderRepo, sampleRepo, view);
    }

    private Sample makeSample(int stock) {
        Sample s = new Sample("테스트시료", 0.9);
        s.setStock(stock);
        return sampleRepo.save(s);
    }

    private Order makeOrder(Long sampleId, int quantity, OrderStatus status) {
        Order o = new Order(sampleId, "테스트고객", quantity);
        o.setStatus(status);
        return orderRepo.save(o);
    }

    // ── showOrderSummary ─────────────────────────────────────────────────────

    @Test
    @DisplayName("상태별 주문 수를 집계한다")
    void 상태별_주문_수를_집계한다() {
        makeOrder(1L, 10, OrderStatus.RESERVED);
        makeOrder(1L, 10, OrderStatus.CONFIRMED);
        makeOrder(1L, 10, OrderStatus.PRODUCING);
        makeOrder(1L, 10, OrderStatus.RELEASE);

        controller.showOrderSummary();

        assertEquals(1L, view.lastOrderCounts.getOrDefault(OrderStatus.RESERVED, 0L));
        assertEquals(1L, view.lastOrderCounts.getOrDefault(OrderStatus.CONFIRMED, 0L));
        assertEquals(1L, view.lastOrderCounts.getOrDefault(OrderStatus.PRODUCING, 0L));
        assertEquals(1L, view.lastOrderCounts.getOrDefault(OrderStatus.RELEASE, 0L));
    }

    @Test
    @DisplayName("REJECTED 주문은 집계에서 제외된다")
    void REJECTED_주문은_집계에서_제외된다() {
        makeOrder(1L, 10, OrderStatus.REJECTED);
        makeOrder(1L, 10, OrderStatus.RESERVED);

        controller.showOrderSummary();

        assertEquals(0L, view.lastOrderCounts.getOrDefault(OrderStatus.REJECTED, 0L));
        assertEquals(1L, view.lastOrderCounts.getOrDefault(OrderStatus.RESERVED, 0L));
    }

    @Test
    @DisplayName("주문이 없으면 모든 상태가 0이다")
    void 주문이_없으면_모든_상태가_0이다() {
        controller.showOrderSummary();

        assertEquals(0L, view.lastOrderCounts.getOrDefault(OrderStatus.RESERVED, 0L));
        assertEquals(0L, view.lastOrderCounts.getOrDefault(OrderStatus.CONFIRMED, 0L));
        assertEquals(0L, view.lastOrderCounts.getOrDefault(OrderStatus.PRODUCING, 0L));
        assertEquals(0L, view.lastOrderCounts.getOrDefault(OrderStatus.RELEASE, 0L));
    }

    // ── showInventorySummary ─────────────────────────────────────────────────

    @Test
    @DisplayName("시료별 재고와 주문 수량을 보여준다")
    void 시료별_재고와_주문_수량을_보여준다() {
        Sample s = makeSample(50);
        makeOrder(s.getId(), 10, OrderStatus.RESERVED);

        controller.showInventorySummary();

        assertEquals(1, view.shownEntries.size());
        assertEquals(10, view.shownEntries.get(0).activeOrderQty);
    }

    @Test
    @DisplayName("재고가 주문보다 많으면 여유 상태다")
    void 재고가_주문보다_많으면_여유_상태다() {
        Sample s = makeSample(50);
        makeOrder(s.getId(), 10, OrderStatus.RESERVED);

        controller.showInventorySummary();

        assertEquals("여유", view.shownEntries.get(0).stockStatus);
    }

    @Test
    @DisplayName("재고가 주문보다 적으면 부족 상태다")
    void 재고가_주문보다_적으면_부족_상태다() {
        Sample s = makeSample(5);
        makeOrder(s.getId(), 20, OrderStatus.RESERVED);

        controller.showInventorySummary();

        assertEquals("부족", view.shownEntries.get(0).stockStatus);
    }

    @Test
    @DisplayName("재고가 0이면 재고0 상태다")
    void 재고가_0이면_재고0_상태다() {
        makeSample(0);

        controller.showInventorySummary();

        assertEquals("고갈", view.shownEntries.get(0).stockStatus);
    }
}