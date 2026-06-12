# Plan.md — TDD 싸이클 #4

## 목표 기능
**생산 관리** — `ProductionController.listProductionQueue()` 및 `completeProduction()`

PRD 근거: FR-04-1~5 (생산 큐 조회, 생산 수량 계산, FIFO, 생산 완료 → CONFIRMED)

---

## 이번 싸이클에서 변경/추가할 파일

| 파일 | 내용 |
|------|------|
| `model/Sample.java` | `productionCapacity`, `productionTime` 필드 추가 |
| `controller/ProductionController.java` | 생산 큐 조회, 생산 완료 처리 |
| `view/ProductionView.java` | 생산 정보 출력 View |
| `fake/FakeProductionView.java` | 테스트용 View |
| `controller/ProductionControllerTest.java` | 7개 테스트 |

---

## Sample 모델 추가 필드

생산 수량·시간 계산에 필요한 두 필드를 추가한다.

| 필드 | 타입 | 설명 |
|------|------|------|
| `productionCapacity` | int | 1회 생산 용량 |
| `productionTime` | int | 1회 생산 시간 (분) |

**필요 생산 수량 공식**: `ceil(주문수량 / (productionCapacity × 0.9))`  
**예상 생산 시간 공식**: `productionTime × 필요생산수량`

---

## ProductionController 설계

```java
public ProductionController(
    Repository<Order, Long> orderRepository,
    Repository<Sample, Long> sampleRepository,
    ProductionView view
)
```

### listProductionQueue()
- `PRODUCING` 상태 주문만 필터링
- `createdAt` 오름차순 정렬 (FIFO)
- 각 주문의 필요 생산 수량, 예상 생산 시간도 함께 출력

### completeProduction(orderId)
- 주문 미존재 → 오류
- 주문 상태가 `PRODUCING`이 아님 → 오류
- 주문 상태 `PRODUCING` → `CONFIRMED` 전환

---

## 작성할 테스트 목록

| # | 테스트 메서드명 | 검증 내용 |
|---|----------------|-----------|
| 1 | `PRODUCING_주문_목록을_조회한다` | PRODUCING 주문 2건만 출력 (RESERVED는 제외) |
| 2 | `생산_큐는_FIFO_순서로_조회된다` | 먼저 접수된 주문이 목록 앞에 위치 |
| 3 | `PRODUCING_주문이_없으면_빈_목록_메시지를_출력한다` | "생산 중인 주문 없음" 출력 |
| 4 | `생산_완료_처리하면_주문이_CONFIRMED가_된다` | PRODUCING → CONFIRMED |
| 5 | `생산_완료_시_성공_메시지를_출력한다` | 완료 메시지 포함 확인 |
| 6 | `존재하지_않는_주문을_생산_완료하면_거부한다` | orderId=999 → 오류 |
| 7 | `PRODUCING이_아닌_주문은_생산_완료할_수_없다` | RESERVED 주문 → 오류 |

---

## 예상 테스트 구조

```java
@BeforeEach
void setUp() {
    orderRepo = new FakeRepository<>();
    sampleRepo = new FakeRepository<>();
    view = new FakeProductionView();
    controller = new ProductionController(orderRepo, sampleRepo, view);

    // stock=0 → confirmOrder 시 PRODUCING으로 전환됨
    Sample sample = new Sample("테스트시료", 0.9);
    sample.setId(1L);
    sample.setStock(0);
    sample.setProductionCapacity(100);
    sample.setProductionTime(30);
    sampleRepo.save(sample);
}

// FIFO 검증용 헬퍼: PRODUCING 상태 주문 직접 삽입
private Order makeProducingOrder(Long sampleId, int quantity) {
    Order order = new Order(sampleId, quantity, "일반");
    order.setStatus(OrderStatus.PRODUCING);
    return orderRepo.save(order);
}
```

---

## FIFO 구현 방식

`Order.createdAt`이 `LocalDateTime.now()`로 설정되므로, 동시에 생성되면 순서가 불명확할 수 있다.
테스트에서는 **orderId(Long) 오름차순**을 FIFO 기준으로 삼고,
`listProductionQueue()`는 `id` 오름차순으로 정렬한다.

---

## 다음 싸이클 예고

싸이클 #5: `ShippingController` — 출하 처리
- CONFIRMED 주문 목록 조회
- 출하 처리 → RELEASE 전환
