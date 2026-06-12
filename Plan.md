# TDD 싸이클 #6 — DashboardController (대시보드)

## 목표

시스템 전반의 상태를 한눈에 파악할 수 있는 `DashboardController`를 구현한다.

---

## 생성할 파일

| 파일 | 역할 |
|---|---|
| `src/main/java/org/example/controller/DashboardController.java` | 대시보드 컨트롤러 |
| `src/main/java/org/example/view/DashboardView.java` | 대시보드 뷰 |
| `src/test/java/org/example/fake/FakeDashboardView.java` | 테스트용 Fake 뷰 |
| `src/test/java/org/example/controller/DashboardControllerTest.java` | 테스트 클래스 |

---

## DashboardController 메서드

### `showOrderSummary()`
- 상태별(`RESERVED` / `CONFIRMED` / `PRODUCING` / `RELEASE`) 주문 수를 집계해 뷰에 전달한다.
- `REJECTED` 주문은 집계에서 반드시 제외한다.
- 주문이 없으면 모든 상태의 카운트가 0이다.

### `showInventorySummary()`
- 각 시료별 재고 수량(`stock`)과 활성 주문 수량(RESERVED + PRODUCING 상태의 합계)을 뷰에 전달한다.
- 재고 상태는 아래 기준으로 분류한다:

| 조건 | 상태 |
|---|---|
| `stock == 0` | 재고0 |
| `stock < 활성 주문 수량` | 부족 |
| `stock >= 활성 주문 수량` | 여유 |

---

## 테스트 목록 (7개)

### showOrderSummary — 3개

| # | 테스트명 | 검증 내용 |
|---|---|---|
| 1 | `상태별_주문_수를_집계한다` | RESERVED 1 / CONFIRMED 1 / PRODUCING 1 / RELEASE 1 저장 → 각 count 1 |
| 2 | `REJECTED_주문은_집계에서_제외된다` | REJECTED 주문 포함 → summary에 REJECTED count 없음 (혹은 0) |
| 3 | `주문이_없으면_모든_상태가_0이다` | 주문 없음 → 모든 count == 0 |

### showInventorySummary — 4개

| # | 테스트명 | 검증 내용 |
|---|---|---|
| 4 | `시료별_재고와_주문_수량을_보여준다` | 시료 1개, RESERVED 주문 1개 → shownSamples에 포함 |
| 5 | `재고가_주문보다_많으면_여유_상태다` | stock=50, 활성주문=10 → 상태 "여유" |
| 6 | `재고가_주문보다_적으면_부족_상태다` | stock=5, 활성주문=20 → 상태 "부족" |
| 7 | `재고가_0이면_재고0_상태다` | stock=0 → 상태 "재고0" |

---

## 활성 주문 수량 정의

재고를 소비하는 주문: `RESERVED` + `PRODUCING` 상태의 해당 시료 주문 수량 합계.  
`CONFIRMED` / `RELEASE`는 이미 처리 완료 → 재고 집계 제외.

---

## 의존성

- `Repository<Order, Long>` — `FakeRepository<Order>` 재사용
- `Repository<Sample, Long>` — `FakeRepository<Sample>` 재사용
- `DashboardView` / `FakeDashboardView` — OrderSummary, InventoryEntry 캡처

---

## 검토 요청

위 Plan을 승인해 주시면 RED 단계(실패 테스트 작성)를 진행합니다.
