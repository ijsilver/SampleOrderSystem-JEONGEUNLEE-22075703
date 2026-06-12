package org.example.controller;

import org.example.repository.InMemoryRepository;
import org.example.fake.FakeSampleView;
import org.example.model.Sample;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SampleControllerTest {

    private InMemoryRepository<Sample> repo;
    private FakeSampleView view;
    private SampleController controller;

    @BeforeEach
    void setUp() {
        repo = new InMemoryRepository<>();
        view = new FakeSampleView();
        controller = new SampleController(repo, view);
    }

    // ── addSample ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("시료를 정상 등록한다")
    void 시료를_정상_등록한다() {
        controller.addSample("테스트시료A", 0.9, 0, 0);

        assertEquals(1, repo.findAll().size());
        assertEquals("테스트시료A", repo.findAll().get(0).getName());
        assertTrue(view.messages.stream().anyMatch(m -> m.contains("등록")));
    }

    @Test
    @DisplayName("이름이 빈 문자열이면 등록을 거부한다")
    void 이름이_빈_문자열이면_등록을_거부한다() {
        controller.addSample("", 0.9, 0, 0);

        assertTrue(repo.findAll().isEmpty());
        assertTrue(view.hasError());
    }

    @Test
    @DisplayName("이름이 공백만 있으면 등록을 거부한다")
    void 이름이_공백만_있으면_등록을_거부한다() {
        controller.addSample("   ", 0.9, 0, 0);

        assertTrue(repo.findAll().isEmpty());
        assertTrue(view.hasError());
    }

    @Test
    @DisplayName("이름이 null이면 등록을 거부한다")
    void 이름이_null이면_등록을_거부한다() {
        controller.addSample(null, 0.9, 0, 0);

        assertTrue(repo.findAll().isEmpty());
        assertTrue(view.hasError());
    }

    @Test
    @DisplayName("수율이 0 미만이면 등록을 거부한다")
    void 수율이_0미만이면_등록을_거부한다() {
        controller.addSample("시료A", -0.01, 0, 0);

        assertTrue(repo.findAll().isEmpty());
        assertTrue(view.hasError());
    }

    @Test
    @DisplayName("수율이 1 초과이면 등록을 거부한다")
    void 수율이_1초과이면_등록을_거부한다() {
        controller.addSample("시료A", 1.01, 0, 0);

        assertTrue(repo.findAll().isEmpty());
        assertTrue(view.hasError());
    }

    // ── listSamples ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("전체 시료 목록을 조회한다")
    void 전체_시료_목록을_조회한다() {
        controller.addSample("시료A", 0.9, 0, 0);
        controller.addSample("시료B", 0.8, 0, 0);
        view.messages.clear();

        controller.listSamples();

        assertEquals(2, view.messages.size());
    }

    @Test
    @DisplayName("등록된 시료가 없으면 빈 목록 메시지를 출력한다")
    void 등록된_시료가_없으면_빈_목록_메시지를_출력한다() {
        controller.listSamples();

        assertTrue(view.messages.stream().anyMatch(m -> m.contains("등록된 시료 없음")));
    }

    // ── searchByName ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("이름으로 시료를 검색한다")
    void 이름으로_시료를_검색한다() {
        controller.addSample("알파시료", 0.9, 0, 0);
        controller.addSample("베타시료", 0.8, 0, 0);
        controller.addSample("알파베타시료", 0.7, 0, 0);
        view.messages.clear();

        controller.searchByName("알파");

        assertEquals(2, view.messages.size());
    }

    @Test
    @DisplayName("검색어가 빈 문자열이면 전체 시료를 반환한다")
    void 검색어가_빈_문자열이면_전체_시료를_반환한다() {
        controller.addSample("시료A", 0.9, 0, 0);
        controller.addSample("시료B", 0.8, 0, 0);
        view.messages.clear();

        controller.searchByName("");

        assertEquals(2, view.messages.size());
    }
}
