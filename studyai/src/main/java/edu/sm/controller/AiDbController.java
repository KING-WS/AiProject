package edu.sm.controller;

import edu.sm.app.dto.Menu;
import edu.sm.app.dto.SideDish;
import edu.sm.app.dto.Topping;
import edu.sm.app.service.MenuService;
import edu.sm.app.service.SideDishService;
import edu.sm.app.service.ToppingService;
import edu.sm.app.springai.service2.AiServiceshop;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/ai/db")
@Slf4j
@RequiredArgsConstructor
public class AiDbController {

    private final AiServiceshop aiServiceDbBased;
    private final MenuService menuService;
    private final ToppingService toppingService;
    private final SideDishService sideDishService;

    /**
     * DB 기반 주문 처리
     */
    @PostMapping("/order")
    public String processOrder(@RequestParam("order") String order) {
        try {
            log.info("주문 요청: {}", order);
            return aiServiceDbBased.processOrder(order);
        } catch (Exception e) {
            log.error("주문 처리 중 오류 발생", e);
            return "{\"error\": \"주문 처리 중 오류가 발생했습니다.\"}";
        }
    }

    /**
     * 모든 메뉴 조회
     */
    @GetMapping("/menus")
    public List<Menu> getAllMenus() {
        try {
            return menuService.get();
        } catch (Exception e) {
            log.error("메뉴 조회 중 오류 발생", e);
            return List.of();
        }
    }

    /**
     * 사용 가능한 메뉴 조회
     */
    @GetMapping("/menus/available")
    public List<Menu> getAvailableMenus() {
        try {
            return menuService.getAvailable();
        } catch (Exception e) {
            log.error("사용 가능한 메뉴 조회 중 오류 발생", e);
            return List.of();
        }
    }

    /**
     * 카테고리별 메뉴 조회
     */
    @GetMapping("/menus/category/{category}")
    public List<Menu> getMenusByCategory(@PathVariable String category) {
        try {
            return menuService.getByCategory(category);
        } catch (Exception e) {
            log.error("카테고리별 메뉴 조회 중 오류 발생", e);
            return List.of();
        }
    }

    /**
     * 모든 토핑 조회
     */
    @GetMapping("/toppings")
    public List<Topping> getAllToppings() {
        try {
            return toppingService.get();
        } catch (Exception e) {
            log.error("토핑 조회 중 오류 발생", e);
            return List.of();
        }
    }

    /**
     * 사용 가능한 토핑 조회
     */
    @GetMapping("/toppings/available")
    public List<Topping> getAvailableToppings() {
        try {
            return toppingService.getAvailable();
        } catch (Exception e) {
            log.error("사용 가능한 토핑 조회 중 오류 발생", e);
            return List.of();
        }
    }

    /**
     * 모든 사이드 메뉴 조회
     */
    @GetMapping("/side-dishes")
    public List<SideDish> getAllSideDishes() {
        try {
            return sideDishService.get();
        } catch (Exception e) {
            log.error("사이드 메뉴 조회 중 오류 발생", e);
            return List.of();
        }
    }

    /**
     * 사용 가능한 사이드 메뉴 조회
     */
    @GetMapping("/side-dishes/available")
    public List<SideDish> getAvailableSideDishes() {
        try {
            return sideDishService.getAvailable();
        } catch (Exception e) {
            log.error("사용 가능한 사이드 메뉴 조회 중 오류 발생", e);
            return List.of();
        }
    }

    /**
     * 메뉴 추가
     */
    @PostMapping("/menus")
    public String addMenu(@RequestBody Menu menu) {
        try {
            menuService.register(menu);
            return "메뉴가 성공적으로 추가되었습니다.";
        } catch (Exception e) {
            log.error("메뉴 추가 중 오류 발생", e);
            return "메뉴 추가 중 오류가 발생했습니다.";
        }
    }

    /**
     * 토핑 추가
     */
    @PostMapping("/toppings")
    public String addTopping(@RequestBody Topping topping) {
        try {
            toppingService.register(topping);
            return "토핑이 성공적으로 추가되었습니다.";
        } catch (Exception e) {
            log.error("토핑 추가 중 오류 발생", e);
            return "토핑 추가 중 오류가 발생했습니다.";
        }
    }

    /**
     * 사이드 메뉴 추가
     */
    @PostMapping("/side-dishes")
    public String addSideDish(@RequestBody SideDish sideDish) {
        try {
            sideDishService.register(sideDish);
            return "사이드 메뉴가 성공적으로 추가되었습니다.";
        } catch (Exception e) {
            log.error("사이드 메뉴 추가 중 오류 발생", e);
            return "사이드 메뉴 추가 중 오류가 발생했습니다.";
        }
    }
}
