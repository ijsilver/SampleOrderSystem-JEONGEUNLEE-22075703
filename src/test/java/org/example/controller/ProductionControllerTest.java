package org.example.controller;

import org.example.fake.FakeProductionView;
import org.example.fake.FakeRepository;
import org.example.model.Order;
import org.example.model.OrderStatus;
import org.example.model.Sample;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProductionControllerTest {

    private FakeRepository<Order> orderRepo;
    private FakeRepository<Sample> sampleRepo;
    private FakeProductionView view;
    private ProductionController controller;

    @BeforeEach
    void setUp() {
        orderRepo = new FakeRepository<>();
        sampleRepo = new FakeRepository<>();
        view = new FakeProductionView();
        controller = new ProductionController(orderRepo, sampleRepo, view);

        Sample sample = new Sample("테스트시료", 0.9);
        sample.setId(1L);
        sample.setStock(0);
        sample.setProductionCapacity(100);
        sample.setProductionTime(30);
        sampleRepo.save(sample);
    }

    private Order makeProducingOrder(int quantity) {
        Order order = new Order(1L, "테스트고객", quantity);
        order.setStatus(OrderStatus.PRODUCING);
        return orderRepo.save(order);
    }

    // ── listProductionQueue ──────────────────────────────────────────────────

    @Test
    @DisplayName("PRODUCING 주문 목록을 조회한다")
    void PRODUCING_주문_목록을_조회한다() {
        makeProducingOrder(10);
        makeProducingOrder(20);
        Order reserved = new Order(1L, "테스트고객", 5); // RESERVED — 제외되어야 함
        orderRepo.save(reserved);

        controller.listProductionQueue();

        assertEquals(2, view.shownOrders.size());
    }

    @Test
    @DisplayName("생산 큐는 FIFO 순서로 조회된다")
    void 생산_큐는_FIFO_순서로_조회된다() {
        Order first = makeProducingOrder(10);
        Order second = makeProducingOrder(20);
        Order third = makeProducingOrder(30);

        controller.listProductionQueue();

        assertEquals(first.getId(), view.shownOrders.get(0).getId());
        assertEquals(second.getId(), view.shownOrders.get(1).getId());
        assertEquals(third.getId(), view.shownOrders.get(2).getId());
    }

    @Test
    @DisplayName("PRODUCING 주문이 없으면 빈 목록 메시지를 출력한다")
    void PRODUCING_주문이_없으면_빈_목록_메시지를_출력한다() {
        controller.listProductionQueue();

        assertTrue(view.messages.stream().anyMatch(m -> m.contains("생산 중인 주문 없음")));
    }

    // ── completeProduction ───────────────────────────────────────────────────

    @Test
    @DisplayName("수량만큼 생산하면 주문이 CONFIRMED가 된다")
    void 수량만큼_생산하면_주문이_CONFIRMED가_된다() {
        Order order = makeProducingOrder(3);

        controller.completeProduction(order.getId());
        controller.completeProduction(order.getId());
        controller.completeProduction(order.getId());

        assertEquals(OrderStatus.CONFIRMED, orderRepo.findById(order.getId()).get().getStatus());
    }

    @Test
    @DisplayName("1개 생산 시 수량 미달이면 PRODUCING 상태를 유지한다")
    void 생산_1개_처리_수량_미달이면_PRODUCING_유지한다() {
        Order order = makeProducingOrder(3);

        controller.completeProduction(order.getId());

        assertEquals(OrderStatus.PRODUCING, orderRepo.findById(order.getId()).get().getStatus());
        assertEquals(1, orderRepo.findById(order.getId()).get().getProducedQuantity());
    }

    @Test
    @DisplayName("생산 완료 시 성공 메시지를 출력한다")
    void 생산_완료_시_성공_메시지를_출력한다() {
        Order order = makeProducingOrder(1);

        controller.completeProduction(order.getId());

        assertTrue(view.messages.stream().anyMatch(m -> m.contains("완료")));
    }

    @Test
    @DisplayName("존재하지 않는 주문을 생산 완료하면 거부한다")
    void 존재하지_않는_주문을_생산_완료하면_거부한다() {
        controller.completeProduction(999L);

        assertTrue(view.hasError());
    }

    @Test
    @DisplayName("PRODUCING이 아닌 주문은 생산 완료할 수 없다")
    void PRODUCING이_아닌_주문은_생산_완료할_수_없다() {
        Order reserved = new Order(1L, "테스트고객", 10); // RESERVED 상태
        orderRepo.save(reserved);

        controller.completeProduction(reserved.getId());

        assertTrue(view.hasError());
        assertEquals(OrderStatus.RESERVED, orderRepo.findById(reserved.getId()).get().getStatus());
    }
}
