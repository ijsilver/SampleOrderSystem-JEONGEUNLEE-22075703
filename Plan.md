# Plan.md — TDD 싸이클 #1

## 목표 기능
**시료(Sample) 등록 및 조회** — `SampleController`의 핵심 CRUD 동작

---

## 프로젝트 전체 구조 (확정 후 단계적 구현)

```
src/
├── main/java/org/example/
│   ├── Main.java
│   ├── model/
│   │   ├── Sample.java          ← 이번 싸이클
│   │   ├── Order.java
│   │   └── OrderStatus.java     (enum)
│   ├── repository/
│   │   ├── Repository.java      ← data-persistence에서 복사
│   │   └── JsonRepository.java  ← data-persistence에서 복사
│   ├── controller/
│   │   ├── SampleController.java ← 이번 싸이클
│   │   ├── OrderController.java
│   │   ├── ProductionController.java
│   │   └── ShippingController.java
│   ├── view/
│   │   ├── SampleView.java
│   │   ├── OrderView.java
│   │   ├── DashboardView.java
│   │   └── ProductionView.java
│   └── console/
│       └── ConsoleMenu.java
└── test/java/org/example/
    └── controller/
        └── SampleControllerTest.java ← 이번 싸이클
```

---

## 이번 싸이클 범위

`Sample` 도메인 모델과 `SampleController`의 등록·조회·검색 동작을 테스트한다.

`Repository`는 `data-persistence`의 코드를 그대로 재사용하므로 별도 테스트하지 않는다.
테스트에서는 `JsonRepository` 대신 **인메모리 가짜 저장소(FakeRepository)**를 사용한다.

---

## 작성할 테스트 목록

### SampleControllerTest

| # | 테스트 메서드명 | 검증 내용 |
|---|----------------|-----------|
| 1 | `시료를_정상_등록한다` | 유효한 이름·수율로 등록 시 저장소에 저장되고 성공 메시지 출력 |
| 2 | `이름이_빈_문자열이면_등록을_거부한다` | name = "" → 오류 메시지 출력, 저장소에 저장 안 됨 |
| 3 | `이름이_null이면_등록을_거부한다` | name = null → 오류 메시지 출력 |
| 4 | `수율이_0미만이면_등록을_거부한다` | yield = -0.1 → 오류 메시지 출력 |
| 5 | `수율이_1초과이면_등록을_거부한다` | yield = 1.1 → 오류 메시지 출력 |
| 6 | `전체_시료_목록을_조회한다` | 2개 등록 후 listSamples() → 2개 출력 |
| 7 | `등록된_시료가_없으면_빈_목록_메시지를_출력한다` | 저장소 비어있을 때 listSamples() → "등록된 시료 없음" 출력 |
| 8 | `이름으로_시료를_검색한다` | "A" 포함 이름 검색 → 해당 시료만 출력 |

---

## 예상 테스트 구조

```java
// 예시: 테스트 #1
@Test
@DisplayName("시료를 정상 등록한다")
void 시료를_정상_등록한다() {
    // given
    FakeRepository<Sample> repo = new FakeRepository<>();
    FakeSampleView view = new FakeSampleView();
    SampleController controller = new SampleController(repo, view);

    // when
    controller.addSample("테스트시료A", 0.9);

    // then
    assertEquals(1, repo.findAll().size());
    assertEquals("테스트시료A", repo.findAll().get(0).getName());
    assertTrue(view.lastMessage.contains("등록"));
}
```

---

## Sample 모델 예상 필드

```java
public class Sample {
    private Long id;
    private String name;
    private LocalDateTime createdAt;
    private double yield;   // 0.0 ~ 1.0
}
```

---

## 엣지 케이스

- 수율 경계값: 0.0 (허용), 1.0 (허용), -0.01 (거부), 1.01 (거부)
- 이름 공백: `"  "` (blank) → 거부
- 검색어가 빈 문자열이면 전체 반환

---

## 다음 싸이클 예고

싸이클 #2: `OrderController.placeOrder()` — 시료 주문 접수 (RESERVED 상태 생성)
