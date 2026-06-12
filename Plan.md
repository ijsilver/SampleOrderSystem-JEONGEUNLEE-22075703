# Plan.md — TDD 싸이클 #3

## 목표 기능
**주문 확정 / 취소** — `OrderController.confirmOrder()` 및 `cancelOrder()`

PRD 근거: FR-03-1~5 (RESERVED 목록 조회, 재고 판단, CONFIRMED/PRODUCING 전환, REJECTED 전환)

---

## 이번 싸이클에서 변경/추가할 파일

| 파일 | 변경 내용 |
|------|-----------|
| `model/Sample.java` | `stock` 필드 추가 (현재 보유 수량) |
| `controller/OrderController.java` | `confirmOrder()`, `cancelOrder()` 구현 |
| `controller/OrderControllerTest.java` | 확정/취소 테스트 7개 추가 |

---

## Sample 모델 변경

`stock` 필드를 추가한다. 재고 판단의 기준이 된다.

```java
// 추가
private int stock;

public int getStock() { return stock; }
public void setStock(int stock) { this.stock = stock; }
```

생성자 `Sample(String name, double yield)`는 유지하고,
`stock`은 별도 setter로 설정하거나 새 생성자를 추가한다.

---

## confirmOrder 설계

```
confirmOrder(orderId)
  ├─ 주문 미존재 → 오류
  ├─ 주문 상태가 RESERVED가 아님 → 오류
  ├─ 시료 재고(stock) >= 주문 수량(quantity)
  │       └─ 주문 상태 → CONFIRMED
  └─ 시료 재고(stock) < 주문 수량(quantity)
          └─ 주문 상태 → PRODUCING
```

재고 차감은 이번 싸이클 범위 밖으로 둔다 (싸이클 #4 생산관리에서 다룸).

---

## cancelOrder 설계

```
cancelOrder(orderId)
  ├─ 주문 미존재 → 오류
  ├─ 주문 상태가 RESERVED가 아님 → 오류
  └─ 주문 상태 → REJECTED
```

---

## 작성할 테스트 목록

### confirmOrder

| # | 테스트 메서드명 | 검증 내용 |
|---|----------------|-----------|
| 1 | `재고가_충분하면_주문을_CONFIRMED으로_확정한다` | stock=20, qty=10 → 상태 CONFIRMED |
| 2 | `재고가_부족하면_주문을_PRODUCING으로_전환한다` | stock=5, qty=10 → 상태 PRODUCING |
| 3 | `재고와_수량이_같으면_CONFIRMED으로_확정한다` | stock=10, qty=10 → 상태 CONFIRMED (경계값) |
| 4 | `존재하지_않는_주문을_확정하면_거부한다` | orderId=999 → 오류 |
| 5 | `RESERVED가_아닌_주문은_확정할_수_없다` | 이미 CONFIRMED인 주문 → 오류 |

### cancelOrder

| # | 테스트 메서드명 | 검증 내용 |
|---|----------------|-----------|
| 6 | `RESERVED_주문을_취소하면_REJECTED가_된다` | RESERVED → 상태 REJECTED |
| 7 | `존재하지_않는_주문을_취소하면_거부한다` | orderId=999 → 오류 |
| 8 | `RESERVED가_아닌_주문은_취소할_수_없다` | CONFIRMED인 주문 → 오류 |

---

## 예상 테스트 구조

```java
@Test
@DisplayName("재고가 충분하면 주문을 CONFIRMED으로 확정한다")
void 재고가_충분하면_주문을_CONFIRMED으로_확정한다() {
    // given
    Sample sample = new Sample("시료A", 0.9);
    sample.setId(1L);
    sample.setStock(20);          // 재고 20개
    sampleRepo.save(sample);

    controller.placeOrder(1L, 10, "일반");   // 수량 10개 주문
    Long orderId = orderRepo.findAll().get(0).getId();

    // when
    controller.confirmOrder(orderId);

    // then
    Order confirmed = orderRepo.findAll().get(0);
    assertEquals(OrderStatus.CONFIRMED, confirmed.getStatus());
}
```

---

## 엣지 케이스

- 재고 경계값: stock == quantity → CONFIRMED (같으면 충분으로 판단)
- 재고 0인 경우: stock=0, qty=1 → PRODUCING
- 이미 CONFIRMED/PRODUCING/REJECTED/RELEASE 상태 → 확정/취소 불가

---

## FakeRepository update() 활용

상태 변경은 `orderRepository.update(orderId, updatedOrder)`를 사용한다.
`FakeRepository.update()`는 싸이클 #2에서 이미 구현돼 있다.

---

## 다음 싸이클 예고

싸이클 #4: `ProductionController` — 생산 큐 관리 및 생산 완료 처리
- PRODUCING 주문 목록 조회
- 생산 완료 처리 → CONFIRMED 전환
- FIFO 큐 순서 검증
