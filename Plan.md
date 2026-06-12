# TDD 싸이클 #5 — ShippingController (출하 처리)

## 목표

`CONFIRMED` 상태 주문을 출하 처리(`RELEASE`)하는 `ShippingController`를 구현한다.

---

## 생성할 파일

| 파일 | 역할 |
|---|---|
| `src/main/java/org/example/controller/ShippingController.java` | 출하 처리 컨트롤러 |
| `src/main/java/org/example/view/ShippingView.java` | 출하 처리 뷰 |
| `src/test/java/org/example/fake/FakeShippingView.java` | 테스트용 Fake 뷰 |
| `src/test/java/org/example/controller/ShippingControllerTest.java` | 테스트 클래스 |

---

## ShippingController 메서드

### `listConfirmedOrders()`
- `CONFIRMED` 상태 주문 목록을 조회해 뷰에 전달한다.
- `CONFIRMED` 주문이 없으면 "출하 대기 주문 없음" 메시지를 출력한다.
- `CONFIRMED` 이외 상태의 주문은 포함하지 않는다.

### `shipOrder(Long orderId)`
- 주문 ID로 주문을 찾아 상태를 `CONFIRMED` → `RELEASE`로 변경한다.
- 성공 시 성공 메시지를 출력한다.
- 존재하지 않는 주문 ID이면 에러 메시지를 출력하고 종료한다.
- `CONFIRMED`가 아닌 주문에 출하 처리를 시도하면 에러 메시지를 출력하고 상태를 변경하지 않는다.

---

## 테스트 목록 (7개)

### listConfirmedOrders — 3개

| # | 테스트명 | 검증 내용 |
|---|---|---|
| 1 | `CONFIRMED_주문_목록을_조회한다` | CONFIRMED 주문 2개 저장 → `shownOrders.size() == 2` |
| 2 | `CONFIRMED_주문이_없으면_빈_목록_메시지를_출력한다` | 주문 없음 → messages에 "없음" 포함 |
| 3 | `CONFIRMED_이외_상태_주문은_목록에_포함되지_않는다` | CONFIRMED 1개 + RESERVED 1개 → `shownOrders.size() == 1` |

### shipOrder — 4개

| # | 테스트명 | 검증 내용 |
|---|---|---|
| 4 | `출하_처리하면_주문이_RELEASE가_된다` | CONFIRMED 주문 → `shipOrder` → status == RELEASE |
| 5 | `출하_처리_시_성공_메시지를_출력한다` | CONFIRMED 주문 → `shipOrder` → messages에 "완료" 포함 |
| 6 | `존재하지_않는_주문을_출하하면_거부한다` | ID 999 → `shipOrder` → `hasError() == true` |
| 7 | `CONFIRMED가_아닌_주문은_출하할_수_없다` | RESERVED 주문 → `shipOrder` → 에러 + 상태 유지(RESERVED) |

---

## 의존성

- `Repository<Order, Long>` — 기존 `FakeRepository<Order>` 재사용
- `ShippingView` / `FakeShippingView` — messages, shownOrders, errors 캡처
- 새 도메인 모델 추가 없음

---

## 검토 요청

위 Plan을 승인해 주시면 RED 단계(실패 테스트 작성)를 진행합니다.
