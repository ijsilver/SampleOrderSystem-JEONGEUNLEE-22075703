package org.example.controller;

import org.example.fake.FakeOrderView;
import org.example.fake.FakeRepository;
import org.example.model.Order;
import org.example.model.OrderStatus;
import org.example.model.Sample;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrderControllerTest {

    private FakeRepository<Order> orderRepo;
    private FakeRepository<Sample> sampleRepo;
    private FakeOrderView view;
    private OrderController controller;

    @BeforeEach
    void setUp() {
        orderRepo = new FakeRepository<>();
        sampleRepo = new FakeRepository<>();
        view = new FakeOrderView();
        controller = new OrderController(orderRepo, sampleRepo, view);

        Sample sample = new Sample("테스트시료", 0.9);
        sample.setId(1L);
        sampleRepo.save(sample);
    }

    // ── placeOrder ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("주문을 정상 접수한다")
    void 주문을_정상_접수한다() {
        controller.placeOrder(1L, 10, "일반");

        assertEquals(1, orderRepo.findAll().size());
        assertTrue(view.messages.stream().anyMatch(m -> m.contains("접수")));
    }

    @Test
    @DisplayName("접수된 주문의 초기 상태는 RESERVED이다")
    void 접수된_주문의_초기_상태는_RESERVED이다() {
        controller.placeOrder(1L, 10, "일반");

        Order saved = orderRepo.findAll().get(0);
        assertEquals(OrderStatus.RESERVED, saved.getStatus());
    }

    @Test
    @DisplayName("수량이 0이면 주문을 거부한다")
    void 수량이_0이면_주문을_거부한다() {
        controller.placeOrder(1L, 0, "일반");

        assertTrue(orderRepo.findAll().isEmpty());
        assertTrue(view.hasError());
    }

    @Test
    @DisplayName("수량이 음수이면 주문을 거부한다")
    void 수량이_음수이면_주문을_거부한다() {
        controller.placeOrder(1L, -1, "일반");

        assertTrue(orderRepo.findAll().isEmpty());
        assertTrue(view.hasError());
    }

    @Test
    @DisplayName("주문 유형이 null이면 주문을 거부한다")
    void 주문유형이_null이면_주문을_거부한다() {
        controller.placeOrder(1L, 10, null);

        assertTrue(orderRepo.findAll().isEmpty());
        assertTrue(view.hasError());
    }

    @Test
    @DisplayName("주문 유형이 빈 문자열이면 주문을 거부한다")
    void 주문유형이_빈_문자열이면_주문을_거부한다() {
        controller.placeOrder(1L, 10, "");

        assertTrue(orderRepo.findAll().isEmpty());
        assertTrue(view.hasError());
    }

    @Test
    @DisplayName("존재하지 않는 시료 ID로 주문하면 거부한다")
    void 존재하지_않는_시료ID로_주문하면_거부한다() {
        controller.placeOrder(999L, 10, "일반");

        assertTrue(orderRepo.findAll().isEmpty());
        assertTrue(view.hasError());
    }

    // ── listOrders ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("주문 목록을 조회한다")
    void 주문_목록을_조회한다() {
        controller.placeOrder(1L, 10, "일반");
        controller.placeOrder(1L, 5, "긴급");
        controller.placeOrder(1L, 20, "일반");
        view.messages.clear();

        controller.listOrders();

        assertEquals(3, view.messages.size());
    }

    @Test
    @DisplayName("주문이 없으면 빈 목록 메시지를 출력한다")
    void 주문이_없으면_빈_목록_메시지를_출력한다() {
        controller.listOrders();

        assertTrue(view.messages.stream().anyMatch(m -> m.contains("접수된 주문 없음")));
    }
}
