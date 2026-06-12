package org.example;

import org.example.controller.*;
import org.example.model.Sample;
import org.example.model.Order;
import org.example.repository.InMemoryRepository;
import org.example.view.*;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Main {

    static final String LINE  = "-".repeat(50);
    static final String DLINE = "=".repeat(50);

    static Scanner sc;
    static InMemoryRepository<Sample> sampleRepo;
    static InMemoryRepository<Order>  orderRepo;
    static SampleController     sampleCtrl;
    static OrderController      orderCtrl;
    static ProductionController prodCtrl;
    static ShippingController   shippingCtrl;
    static DashboardController  dashCtrl;

    public static void main(String[] args) throws Exception {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        sc = new Scanner(System.in, StandardCharsets.UTF_8);

        sampleRepo   = new InMemoryRepository<>();
        orderRepo    = new InMemoryRepository<>();
        sampleCtrl   = new SampleController(sampleRepo, new SampleView());
        orderCtrl    = new OrderController(orderRepo, sampleRepo, new OrderView());
        prodCtrl     = new ProductionController(orderRepo, sampleRepo, new ProductionView());
        shippingCtrl = new ShippingController(orderRepo, new ShippingView());
        dashCtrl     = new DashboardController(orderRepo, sampleRepo, new DashboardView());

        initDummyData();

        println(DLINE);
        println("  반도체 시료 수주발주관리 시스템 (S-Semi)");
        println(DLINE);

        while (true) {
            printMainMenu();
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1" -> menuSample();
                case "2" -> menuOrder();
                case "3" -> menuDashboard();
                case "4" -> menuShipping();
                case "5" -> menuProduction();
                case "0" -> { println("  시스템을 종료합니다."); return; }
                default  -> println("  [!] 올바른 메뉴를 선택해 주세요.");
            }
        }
    }

    // ── 메인 메뉴 ────────────────────────────────────────────────────────────

    static void printMainMenu() {
        println("");
        println(LINE);
        println("  [메인 메뉴]");
        println("  1. 시료 관리");
        println("  2. 주문 관리");
        println("  3. 대시보드");
        println("  4. 출하 처리");
        println("  5. 생산 관리");
        println("  0. 종료");
        println(LINE);
        print("  선택 > ");
    }

    // ── 1. 시료 관리 ─────────────────────────────────────────────────────────

    static void menuSample() {
        while (true) {
            println("");
            println(LINE);
            println("  [시료 관리]");
            println("  1. 시료 등록");
            println("  2. 시료 목록 조회");
            println("  3. 시료 검색");
            println("  0. 뒤로");
            println(LINE);
            print("  선택 > ");
            switch (sc.nextLine().trim()) {
                case "1" -> doAddSample();
                case "2" -> sampleCtrl.listSamples();
                case "3" -> doSearchSample();
                case "0" -> { return; }
                default  -> println("  [!] 올바른 메뉴를 선택해 주세요.");
            }
        }
    }

    static void doAddSample() {
        print("  시료 이름 > ");
        String name = sc.nextLine().trim();
        print("  수율 (0.0~1.0) > ");
        double yield;
        try { yield = Double.parseDouble(sc.nextLine().trim()); }
        catch (NumberFormatException e) { println("  [ERROR] 숫자를 입력해 주세요."); return; }

        print("  초기 재고 수량 > ");
        int stock;
        try { stock = Integer.parseInt(sc.nextLine().trim()); }
        catch (NumberFormatException e) { println("  [ERROR] 숫자를 입력해 주세요."); return; }

        print("  생산 용량 (1회) > ");
        int capacity;
        try { capacity = Integer.parseInt(sc.nextLine().trim()); }
        catch (NumberFormatException e) { println("  [ERROR] 숫자를 입력해 주세요."); return; }

        print("  개당 생산시간 (분) > ");
        int time;
        try { time = Integer.parseInt(sc.nextLine().trim()); }
        catch (NumberFormatException e) { println("  [ERROR] 숫자를 입력해 주세요."); return; }

        sampleCtrl.addSample(name, yield);

        // addSample 후 재고/생산 정보 업데이트
        sampleRepo.findAll().stream()
                .filter(s -> s.getName().equals(name))
                .reduce((a, b) -> b) // 가장 마지막 저장된 시료
                .ifPresent(s -> {
                    s.setStock(stock);
                    s.setProductionCapacity(capacity);
                    s.setProductionTime(time);
                    sampleRepo.update(s.getId(), s);
                });
    }

    static void doSearchSample() {
        print("  검색어 > ");
        sampleCtrl.searchByName(sc.nextLine().trim());
    }

    // ── 2. 주문 관리 ─────────────────────────────────────────────────────────

    static void menuOrder() {
        while (true) {
            println("");
            println(LINE);
            println("  [주문 관리]");
            println("  1. 주문 접수");
            println("  2. 전체 주문 목록");
            println("  3. 주문 확정");
            println("  4. 주문 취소");
            println("  0. 뒤로");
            println(LINE);
            print("  선택 > ");
            switch (sc.nextLine().trim()) {
                case "1" -> doPlaceOrder();
                case "2" -> orderCtrl.listOrders();
                case "3" -> doConfirmOrder();
                case "4" -> doCancelOrder();
                case "0" -> { return; }
                default  -> println("  [!] 올바른 메뉴를 선택해 주세요.");
            }
        }
    }

    static void doPlaceOrder() {
        print("  시료 ID > ");
        long sampleId;
        try { sampleId = Long.parseLong(sc.nextLine().trim()); }
        catch (NumberFormatException e) { println("  [ERROR] 숫자를 입력해 주세요."); return; }

        print("  고객명 > ");
        String customerName = sc.nextLine().trim();

        print("  주문 수량 > ");
        int qty;
        try { qty = Integer.parseInt(sc.nextLine().trim()); }
        catch (NumberFormatException e) { println("  [ERROR] 숫자를 입력해 주세요."); return; }

        orderCtrl.placeOrder(sampleId, customerName, qty);
    }

    static void doConfirmOrder() {
        println("  [ RESERVED 주문 목록 ]");
        orderCtrl.listOrders();
        print("  확정할 주문 ID > ");
        try { orderCtrl.confirmOrder(Long.parseLong(sc.nextLine().trim())); }
        catch (NumberFormatException e) { println("  [ERROR] 숫자를 입력해 주세요."); }
    }

    static void doCancelOrder() {
        println("  [ RESERVED 주문 목록 ]");
        orderCtrl.listOrders();
        print("  취소할 주문 ID > ");
        try { orderCtrl.cancelOrder(Long.parseLong(sc.nextLine().trim())); }
        catch (NumberFormatException e) { println("  [ERROR] 숫자를 입력해 주세요."); }
    }

    // ── 3. 대시보드 ──────────────────────────────────────────────────────────

    static void menuDashboard() {
        println("");
        println(LINE);
        println("  [대시보드]");
        println(LINE);
        dashCtrl.showOrderSummary();
        println("");
        dashCtrl.showInventorySummary();
    }

    // ── 4. 출하 처리 ─────────────────────────────────────────────────────────

    static void menuShipping() {
        while (true) {
            println("");
            println(LINE);
            println("  [출하 처리]");
            println("  1. 출하 대기 목록");
            println("  2. 출하 처리");
            println("  0. 뒤로");
            println(LINE);
            print("  선택 > ");
            switch (sc.nextLine().trim()) {
                case "1" -> shippingCtrl.listConfirmedOrders();
                case "2" -> doShipOrder();
                case "0" -> { return; }
                default  -> println("  [!] 올바른 메뉴를 선택해 주세요.");
            }
        }
    }

    static void doShipOrder() {
        println("  [ 출하 대기 목록 ]");
        shippingCtrl.listConfirmedOrders();
        print("  출하할 주문 ID > ");
        try { shippingCtrl.shipOrder(Long.parseLong(sc.nextLine().trim())); }
        catch (NumberFormatException e) { println("  [ERROR] 숫자를 입력해 주세요."); }
    }

    // ── 5. 생산 관리 ─────────────────────────────────────────────────────────

    static void menuProduction() {
        while (true) {
            println("");
            println(LINE);
            println("  [생산 관리]");
            println("  1. 생산 큐 조회");
            println("  2. 생산 완료 처리");
            println("  0. 뒤로");
            println(LINE);
            print("  선택 > ");
            switch (sc.nextLine().trim()) {
                case "1" -> prodCtrl.listProductionQueue();
                case "2" -> doCompleteProduction();
                case "0" -> { return; }
                default  -> println("  [!] 올바른 메뉴를 선택해 주세요.");
            }
        }
    }

    static void doCompleteProduction() {
        println("  [ 생산 큐 ]");
        prodCtrl.listProductionQueue();
        print("  완료할 주문 ID > ");
        try { prodCtrl.completeProduction(Long.parseLong(sc.nextLine().trim())); }
        catch (NumberFormatException e) { println("  [ERROR] 숫자를 입력해 주세요."); }
    }

    // ── 더미 데이터 ───────────────────────────────────────────────────────────

    static void initDummyData() {
        // 시료 3종 등록
        Sample alpha = new Sample("알파-100", 0.92);
        alpha.setStock(50); alpha.setProductionCapacity(100); alpha.setProductionTime(30);
        sampleRepo.save(alpha);

        Sample beta = new Sample("베타-200", 0.85);
        beta.setStock(3); beta.setProductionCapacity(80); beta.setProductionTime(45);
        sampleRepo.save(beta);

        Sample gamma = new Sample("감마-300X", 0.78);
        gamma.setStock(200); gamma.setProductionCapacity(150); gamma.setProductionTime(60);
        sampleRepo.save(gamma);

        // 주문 접수 (RESERVED)
        orderCtrl.placeOrder(1L, "삼성전자", 10);   // 알파 10개 — 재고 충분 → CONFIRMED 예정
        orderCtrl.placeOrder(2L, "SK하이닉스", 20); // 베타 20개 — 재고 부족 → PRODUCING 예정
        orderCtrl.placeOrder(3L, "LG전자", 50);     // 감마 50개 — 재고 충분 → CONFIRMED 예정
        orderCtrl.placeOrder(1L, "현대자동차", 5);  // 알파 5개  — 재고 충분 → CONFIRMED 예정

        // 주문 확정 처리 (재고 자동 판단)
        orderRepo.findAll().forEach(o -> orderCtrl.confirmOrder(o.getId()));

        // 감마 주문(ID=3) 출하까지 완료
        shippingCtrl.shipOrder(3L);
    }

    // ── 유틸 ─────────────────────────────────────────────────────────────────

    static void println(String msg) { System.out.println(msg); }
    static void print(String msg)   { System.out.print(msg); System.out.flush(); }
}