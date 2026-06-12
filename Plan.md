# Plan.md — TDD 싸이클 #2

## 목표 기능
**시료 주문 접수** — `OrderController.placeOrder()` 및 `listOrders()`

PRD 근거: FR-02-1 (주문 요청), FR-02-2 (초기 상태 RESERVED), FR-02-3 (주문 목록 조회)

---

## 이번 싸이클에서 추가할 파일

| 파일 | 위치 | 설명 |
|------|------|------|
| `OrderStatus.java` | `model/` | 주문 상태 enum (RESERVED, PRODUCING, CONFIRMED, RELEASE, REJECTED) |
| `Order.java` | `model/` | 주문 엔티티 (id, sampleId, quantity, orderType, status, createdAt) |
| `OrderView.java` | `view/` | 주문 출력 View |
| `OrderController.java` | `controller/` | 주문 접수·조회 로직 (골격 → GREEN에서 구현) |
| `FakeOrderView.java` | `test/.../fake/` | 테스트용 메시지 캡처 View |
| `OrderControllerTest.java` | `test/.../controller/` | 9개 테스트 |

---

## OrderController 생성자 설계

```java
public OrderController(
    Repository<Order, Long> orderRepository,
    Repository<Sample, Long> sampleRepository,  // 시료 존재 여부 검증용
    OrderView view
)
```

주문 접수 시 `sampleRepository`로 시료 존재 여부를 확인한다.

---

## 작성할 테스트 목록

| # | 테스트 메서드명 | 검증 내용 |
|---|----------------|-----------|
| 1 | `주문을_정상_접수한다` | 유효한 sampleId·수량·주문유형 → 저장소에 저장, 성공 메시지 |
| 2 | `접수된_주문의_초기_상태는_RESERVED이다` | 저장된 주문의 status == RESERVED |
| 3 | `수량이_0이면_주문을_거부한다` | quantity = 0 → 오류, 저장 안 됨 |
| 4 | `수량이_음수이면_주문을_거부한다` | quantity = -1 → 오류, 저장 안 됨 |
| 5 | `주문유형이_null이면_주문을_거부한다` | orderType = null → 오류 |
| 6 | `주문유형이_빈_문자열이면_주문을_거부한다` | orderType = "" → 오류 |
| 7 | `존재하지_않는_시료_ID로_주문하면_거부한다` | sampleRepo에 없는 ID → 오류, 저장 안 됨 |
| 8 | `주문_목록을_조회한다` | 주문 3건 접수 후 listOrders() → 3건 출력 |
| 9 | `주문이_없으면_빈_목록_메시지를_출력한다` | 빈 저장소에서 listOrders() → "접수된 주문 없음" 출력 |

---

## 예상 테스트 구조

```java
@BeforeEach
void setUp() {
    orderRepo = new FakeRepository<>();
    sampleRepo = new FakeRepository<>();
    view = new FakeOrderView();
    controller = new OrderController(orderRepo, sampleRepo, view);

    // 테스트용 시료 사전 등록
    Sample sample = new Sample("테스트시료", 0.9);
    sample.setId(1L);
    sampleRepo.save(sample);
}

@Test
@DisplayName("주문을 정상 접수한다")
void 주문을_정상_접수한다() {
    // given: sampleId=1L, quantity=10, orderType="일반"

    // when
    controller.placeOrder(1L, 10, "일반");

    // then
    assertEquals(1, orderRepo.findAll().size());
    assertTrue(view.messages.stream().anyMatch(m -> m.contains("접수")));
}
```

---

## 엣지 케이스

- 수량 경계값: 1 (허용), 0 (거부), -1 (거부)
- 주문유형 공백(`"  "`) → 거부
- 존재하지 않는 sampleId (예: 999L) → 거부

---

## FakeRepository 보완

현재 `FakeRepository.findById()`가 항상 `Optional.empty()`를 반환한다.
이번 싸이클에서 시료 존재 여부 검증에 `findById`가 필요하므로 동작하도록 수정한다.

```java
// FakeRepository에 추가
@Override
public Optional<T> findById(Long id) {
    return store.stream()
            .filter(e -> id.equals(getId(e)))
            .findFirst();
}
```

단, `getId()`를 리플렉션 없이 처리하기 위해 `FakeRepository`에 id 추적 Map을 추가하거나,
저장 시 id를 직접 부여하는 방식으로 구현한다.

---

## 다음 싸이클 예고

싸이클 #3: `OrderController.confirmOrder()` — 주문 확정/취소
- 재고 충분 → CONFIRMED
- 재고 부족 → PRODUCING (생산 자동 등록)
- 취소 → REJECTED
