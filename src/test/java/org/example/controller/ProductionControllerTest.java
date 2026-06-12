package org.example.controller;

import org.example.fake.FakeProductionView;
import org.example.repository.InMemoryRepository;
import org.example.model.Order;
import org.example.model.OrderStatus;
import org.example.model.Sample;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProductionControllerTest {

    private InMemoryRepository<Order> orderRepo;
    private InMemoryRepository<Sample> sampleRepo;
    private FakeProductionView view;
    private ProductionController controller;

    @BeforeEach
    void setUp() {
        orderRepo = new InMemoryRepository<>();
        sampleRepo = new InMemoryRepository<>();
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
    @DisplayName("생산 완료 처리하면 FIFO 맨 앞 주문이 CONFIRMED가 된다")
    void 생산_완료_처리하면_FIFO_맨_앞_주문이_CONFIRMED가_된다() {
        Order first  = makeProducingOrder(10);
        makeProducingOrder(5);

        controller.completeProduction();

        assertEquals(OrderStatus.CONFIRMED, orderRepo.findById(first.getId()).get().getStatus());
    }

    @Test
    @DisplayName("생산 완료 시 productionQuantity가 producedQuantity에 반영된다")
    void 생산_완료_시_productionQuantity가_producedQuantity에_반영된다() {
        // productionQuantity=17이면 생산 완료 후 producedQuantity도 17
        Order order = makeProducingOrder(20);
        order.setRequiredProductionQty(17);
        orderRepo.update(order.getId(), order);

        controller.completeProduction();

        assertEquals(17, orderRepo.findById(order.getId()).get().getCompletedProductionQty());
    }

    @Test
    @DisplayName("생산 완료 시 성공 메시지를 출력한다")
    void 생산_완료_시_성공_메시지를_출력한다() {
        makeProducingOrder(10);

        controller.completeProduction();

        assertTrue(view.messages.stream().anyMatch(m -> m.contains("완료")));
    }

    @Test
    @DisplayName("PRODUCING 주문이 없으면 생산 완료를 거부한다")
    void PRODUCING_주문이_없으면_생산_완료를_거부한다() {
        controller.completeProduction();

        assertTrue(view.hasError());
    }

    @Test
    @DisplayName("앞 주문 완료 후 다음 FIFO 주문이 처리된다")
    void 앞_주문_완료_후_다음_FIFO_주문이_처리된다() {
        Order first  = makeProducingOrder(10);
        Order second = makeProducingOrder(5);

        controller.completeProduction(); // first 완료
        controller.completeProduction(); // second 완료

        assertEquals(OrderStatus.CONFIRMED, orderRepo.findById(first.getId()).get().getStatus());
        assertEquals(OrderStatus.CONFIRMED, orderRepo.findById(second.getId()).get().getStatus());
    }

    @Test
    @DisplayName("생산 완료 시 수율 적용 양품이 재고에 추가되고 주문수량만큼 차감된다")
    void 생산_완료_시_수율_적용_양품이_재고에_추가되고_주문수량만큼_차감된다() {
        // stock=5, order.qty=20, productionQuantity=17, yield=0.9
        // goodUnits = floor(17*0.9) = 15
        // stock: 5+15-20 = 0
        Sample sample = sampleRepo.findById(1L).get();
        sample.setStock(5);
        sampleRepo.update(1L, sample);

        Order order = makeProducingOrder(20);
        order.setRequiredProductionQty(17);
        orderRepo.update(order.getId(), order);

        controller.completeProduction();

        assertEquals(0, sampleRepo.findById(1L).get().getStock());
    }

    @Test
    @DisplayName("재고가 0인 상태에서 생산 완료 시 수율 적용 양품으로 주문을 충족한다")
    void 재고가_0인_상태에서_생산_완료_시_수율_적용_양품으로_주문을_충족한다() {
        // stock=0, order.qty=10, productionQuantity=12, yield=0.9
        // goodUnits = floor(12*0.9) = 10
        // stock: 0+10-10 = 0
        Order order = makeProducingOrder(10);
        order.setRequiredProductionQty(12);
        orderRepo.update(order.getId(), order);

        controller.completeProduction();

        assertEquals(OrderStatus.CONFIRMED, orderRepo.findById(order.getId()).get().getStatus());
        assertEquals(0, sampleRepo.findById(1L).get().getStock());
    }
}
