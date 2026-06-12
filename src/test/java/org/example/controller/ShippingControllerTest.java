package org.example.controller;

import org.example.repository.InMemoryRepository;
import org.example.fake.FakeShippingView;
import org.example.model.Order;
import org.example.model.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShippingControllerTest {

    private InMemoryRepository<Order> orderRepo;
    private FakeShippingView view;
    private ShippingController controller;

    @BeforeEach
    void setUp() {
        orderRepo = new InMemoryRepository<>();
        view = new FakeShippingView();
        controller = new ShippingController(orderRepo, view);
    }

    private Order makeConfirmedOrder(int quantity) {
        Order order = new Order(1L, "테스트고객", quantity);
        order.setStatus(OrderStatus.CONFIRMED);
        return orderRepo.save(order);
    }

    // ── listConfirmedOrders ──────────────────────────────────────────────────

    @Test
    @DisplayName("CONFIRMED 주문 목록을 조회한다")
    void CONFIRMED_주문_목록을_조회한다() {
        makeConfirmedOrder(10);
        makeConfirmedOrder(20);

        controller.listConfirmedOrders();

        assertEquals(2, view.shownOrders.size());
    }

    @Test
    @DisplayName("CONFIRMED 주문이 없으면 빈 목록 메시지를 출력한다")
    void CONFIRMED_주문이_없으면_빈_목록_메시지를_출력한다() {
        controller.listConfirmedOrders();

        assertTrue(view.messages.stream().anyMatch(m -> m.contains("없음")));
    }

    @Test
    @DisplayName("CONFIRMED 이외 상태 주문은 목록에 포함되지 않는다")
    void CONFIRMED_이외_상태_주문은_목록에_포함되지_않는다() {
        makeConfirmedOrder(10);
        Order reserved = new Order(1L, "테스트고객", 5);
        orderRepo.save(reserved);

        controller.listConfirmedOrders();

        assertEquals(1, view.shownOrders.size());
    }

    // ── shipOrder ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("출하 처리하면 주문이 RELEASE가 된다")
    void 출하_처리하면_주문이_RELEASE가_된다() {
        Order order = makeConfirmedOrder(10);

        controller.shipOrder(order.getId());

        assertEquals(OrderStatus.RELEASE, orderRepo.findById(order.getId()).get().getStatus());
    }

    @Test
    @DisplayName("출하 처리 시 성공 메시지를 출력한다")
    void 출하_처리_시_성공_메시지를_출력한다() {
        Order order = makeConfirmedOrder(10);

        controller.shipOrder(order.getId());

        assertTrue(view.messages.stream().anyMatch(m -> m.contains("완료")));
    }

    @Test
    @DisplayName("존재하지 않는 주문을 출하하면 거부한다")
    void 존재하지_않는_주문을_출하하면_거부한다() {
        controller.shipOrder(999L);

        assertTrue(view.hasError());
    }

    @Test
    @DisplayName("CONFIRMED가 아닌 주문은 출하할 수 없다")
    void CONFIRMED가_아닌_주문은_출하할_수_없다() {
        Order reserved = new Order(1L, "테스트고객", 10);
        orderRepo.save(reserved);

        controller.shipOrder(reserved.getId());

        assertTrue(view.hasError());
        assertEquals(OrderStatus.RESERVED, orderRepo.findById(reserved.getId()).get().getStatus());
    }
}