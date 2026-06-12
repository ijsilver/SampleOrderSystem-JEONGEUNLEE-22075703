package org.example.controller;

import org.example.fake.FakeOrderView;
import org.example.repository.InMemoryRepository;
import org.example.model.Order;
import org.example.model.OrderStatus;
import org.example.model.Sample;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrderControllerTest {

    private InMemoryRepository<Order> orderRepo;
    private InMemoryRepository<Sample> sampleRepo;
    private FakeOrderView view;
    private OrderController controller;

    @BeforeEach
    void setUp() {
        orderRepo = new InMemoryRepository<>();
        sampleRepo = new InMemoryRepository<>();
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
        controller.placeOrder(1L, "홍길동", 10);

        assertEquals(1, orderRepo.findAll().size());
        assertTrue(view.messages.stream().anyMatch(m -> m.contains("접수")));
    }

    @Test
    @DisplayName("접수된 주문의 초기 상태는 RESERVED이다")
    void 접수된_주문의_초기_상태는_RESERVED이다() {
        controller.placeOrder(1L, "홍길동", 10);

        Order saved = orderRepo.findAll().get(0);
        assertEquals(OrderStatus.RESERVED, saved.getStatus());
    }

    @Test
    @DisplayName("수량이 0이면 주문을 거부한다")
    void 수량이_0이면_주문을_거부한다() {
        controller.placeOrder(1L, "홍길동", 0);

        assertTrue(orderRepo.findAll().isEmpty());
        assertTrue(view.hasError());
    }

    @Test
    @DisplayName("수량이 음수이면 주문을 거부한다")
    void 수량이_음수이면_주문을_거부한다() {
        controller.placeOrder(1L, "홍길동", -1);

        assertTrue(orderRepo.findAll().isEmpty());
        assertTrue(view.hasError());
    }

    @Test
    @DisplayName("고객명이 null이면 주문을 거부한다")
    void 고객명이_null이면_주문을_거부한다() {
        controller.placeOrder(1L, null, 10);

        assertTrue(orderRepo.findAll().isEmpty());
        assertTrue(view.hasError());
    }

    @Test
    @DisplayName("고객명이 빈 문자열이면 주문을 거부한다")
    void 고객명이_빈_문자열이면_주문을_거부한다() {
        controller.placeOrder(1L, "", 10);

        assertTrue(orderRepo.findAll().isEmpty());
        assertTrue(view.hasError());
    }

    @Test
    @DisplayName("존재하지 않는 시료 ID로 주문하면 거부한다")
    void 존재하지_않는_시료ID로_주문하면_거부한다() {
        controller.placeOrder(999L, "홍길동", 10);

        assertTrue(orderRepo.findAll().isEmpty());
        assertTrue(view.hasError());
    }

    // ── listOrders ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("주문 목록을 조회한다")
    void 주문_목록을_조회한다() {
        controller.placeOrder(1L, "홍길동", 10);
        controller.placeOrder(1L, "김철수", 5);
        controller.placeOrder(1L, "이영희", 20);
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

    // ── confirmOrder ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("재고가 충분하면 주문을 CONFIRMED으로 확정한다")
    void 재고가_충분하면_주문을_CONFIRMED으로_확정한다() {
        Sample sample = sampleRepo.findById(1L).get();
        sample.setStock(20);
        sampleRepo.update(1L, sample);

        controller.placeOrder(1L, "홍길동", 10);
        Long orderId = orderRepo.findAll().get(0).getId();

        controller.confirmOrder(orderId);

        assertEquals(OrderStatus.CONFIRMED, orderRepo.findAll().get(0).getStatus());
    }

    @Test
    @DisplayName("재고가 부족하면 주문을 PRODUCING으로 전환한다")
    void 재고가_부족하면_주문을_PRODUCING으로_전환한다() {
        Sample sample = sampleRepo.findById(1L).get();
        sample.setStock(5);
        sampleRepo.update(1L, sample);

        controller.placeOrder(1L, "홍길동", 10);
        Long orderId = orderRepo.findAll().get(0).getId();

        controller.confirmOrder(orderId);

        assertEquals(OrderStatus.PRODUCING, orderRepo.findAll().get(0).getStatus());
    }

    @Test
    @DisplayName("재고와 수량이 같으면 CONFIRMED으로 확정한다")
    void 재고와_수량이_같으면_CONFIRMED으로_확정한다() {
        Sample sample = sampleRepo.findById(1L).get();
        sample.setStock(10);
        sampleRepo.update(1L, sample);

        controller.placeOrder(1L, "홍길동", 10);
        Long orderId = orderRepo.findAll().get(0).getId();

        controller.confirmOrder(orderId);

        assertEquals(OrderStatus.CONFIRMED, orderRepo.findAll().get(0).getStatus());
    }

    @Test
    @DisplayName("존재하지 않는 주문을 확정하면 거부한다")
    void 존재하지_않는_주문을_확정하면_거부한다() {
        controller.confirmOrder(999L);

        assertTrue(view.hasError());
    }

    @Test
    @DisplayName("RESERVED가 아닌 주문은 확정할 수 없다")
    void RESERVED가_아닌_주문은_확정할_수_없다() {
        Sample sample = sampleRepo.findById(1L).get();
        sample.setStock(20);
        sampleRepo.update(1L, sample);

        controller.placeOrder(1L, "홍길동", 10);
        Long orderId = orderRepo.findAll().get(0).getId();
        controller.confirmOrder(orderId);   // CONFIRMED 상태로 전환
        view.errors.clear();

        controller.confirmOrder(orderId);   // 이미 CONFIRMED → 거부

        assertTrue(view.hasError());
    }

    @Test
    @DisplayName("주문 확정 시 재고가 차감된다")
    void 주문_확정_시_재고가_차감된다() {
        Sample sample = sampleRepo.findById(1L).get();
        sample.setStock(20);
        sampleRepo.update(1L, sample);

        controller.placeOrder(1L, "홍길동", 10);
        Long orderId = orderRepo.findAll().get(0).getId();

        controller.confirmOrder(orderId);

        assertEquals(10, sampleRepo.findById(1L).get().getStock());
    }

    @Test
    @DisplayName("재고 부족으로 PRODUCING 전환 시 재고는 차감되지 않는다")
    void 재고_부족으로_PRODUCING_전환_시_재고는_차감되지_않는다() {
        Sample sample = sampleRepo.findById(1L).get();
        sample.setStock(5);
        sampleRepo.update(1L, sample);

        controller.placeOrder(1L, "홍길동", 10);
        Long orderId = orderRepo.findAll().get(0).getId();

        controller.confirmOrder(orderId);

        assertEquals(5, sampleRepo.findById(1L).get().getStock());
    }

    @Test
    @DisplayName("재고 부족 시 부족분에 수율 적용한 생산수량을 설정한다")
    void 재고_부족_시_부족분에_수율_적용한_생산수량을_설정한다() {
        // stock=5, qty=20, yield=0.9 → shortage=15 → productionQty=ceil(15/0.9)=17
        Sample sample = sampleRepo.findById(1L).get();
        sample.setStock(5);
        sample.setYield(0.9);
        sampleRepo.update(1L, sample);

        controller.placeOrder(1L, "홍길동", 20);
        Long orderId = orderRepo.findAll().get(0).getId();

        controller.confirmOrder(orderId);

        assertEquals(17, orderRepo.findById(orderId).get().getRequiredProductionQty());
    }

    @Test
    @DisplayName("재고가 0이면 전체 주문수량에 수율 적용한 생산수량을 설정한다")
    void 재고가_0이면_전체_주문수량에_수율_적용한_생산수량을_설정한다() {
        // stock=0, qty=10, yield=0.9 → shortage=10 → productionQty=ceil(10/0.9)=12
        Sample sample = sampleRepo.findById(1L).get();
        sample.setStock(0);
        sample.setYield(0.9);
        sampleRepo.update(1L, sample);

        controller.placeOrder(1L, "홍길동", 10);
        Long orderId = orderRepo.findAll().get(0).getId();

        controller.confirmOrder(orderId);

        assertEquals(12, orderRepo.findById(orderId).get().getRequiredProductionQty());
    }

    // ── cancelOrder ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("RESERVED 주문을 취소하면 REJECTED가 된다")
    void RESERVED_주문을_취소하면_REJECTED가_된다() {
        controller.placeOrder(1L, "홍길동", 10);
        Long orderId = orderRepo.findAll().get(0).getId();

        controller.cancelOrder(orderId);

        assertEquals(OrderStatus.REJECTED, orderRepo.findAll().get(0).getStatus());
    }

    @Test
    @DisplayName("존재하지 않는 주문을 취소하면 거부한다")
    void 존재하지_않는_주문을_취소하면_거부한다() {
        controller.cancelOrder(999L);

        assertTrue(view.hasError());
    }

    @Test
    @DisplayName("RESERVED가 아닌 주문은 취소할 수 없다")
    void RESERVED가_아닌_주문은_취소할_수_없다() {
        Sample sample = sampleRepo.findById(1L).get();
        sample.setStock(20);
        sampleRepo.update(1L, sample);

        controller.placeOrder(1L, "홍길동", 10);
        Long orderId = orderRepo.findAll().get(0).getId();
        controller.confirmOrder(orderId);   // CONFIRMED 상태로 전환
        view.errors.clear();

        controller.cancelOrder(orderId);    // CONFIRMED → 취소 불가

        assertTrue(view.hasError());
    }
}
