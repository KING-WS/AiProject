package edu.sm.app.springai.service2;

import edu.sm.app.dto.Menu;
import edu.sm.app.dto.SideDish;
import edu.sm.app.dto.Topping;
import edu.sm.app.service.MenuService;
import edu.sm.app.service.SideDishService;
import edu.sm.app.service.ToppingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class AiServiceshop {

    private final ChatClient chatClient;
    private final MenuService menuService;
    private final ToppingService toppingService;
    private final SideDishService sideDishService;

    public AiServiceshop(ChatClient.Builder chatClientBuilder,
                         MenuService menuService,
                         ToppingService toppingService,
                         SideDishService sideDishService) {
        this.chatClient = chatClientBuilder.build();
        this.menuService = menuService;
        this.toppingService = toppingService;
        this.sideDishService = sideDishService;
    }

    public Map<String, Object> getMenuData() throws Exception {
        List<Menu> menus = menuService.getAvailable();
        List<Topping> toppings = toppingService.getAvailable();
        List<SideDish> sideDishes = sideDishService.getAvailable();

        Map<String, Object> menuData = new HashMap<>();
        menuData.put("menus", menus);
        menuData.put("toppings", toppings);
        menuData.put("sideDishes", sideDishes);

        return menuData;
    }
    public String getMenuAsString() throws Exception {
        // DB에서 메뉴, 토핑, 사이드메뉴 정보를 가져옴
        List<Menu> menus = menuService.getAvailable();
        List<Topping> toppings = toppingService.getAvailable();
        List<SideDish> sideDishes = sideDishService.getAvailable();

        // 메뉴 정보를 HTML 문자열로 변환
        StringBuilder menuInfo = new StringBuilder();
        menuInfo.append("<h4>📋 메뉴판</h4>");

        menuInfo.append("<h5><strong>음식</strong></h5><ul>");
        for (Menu menu : menus) {
            if (menu.getImageName() != null && !menu.getImageName().isEmpty()) {
                menuInfo.append(String.format("<li><img src='/image/%s' alt='%s' style='width:60px;height:40px;object-fit:cover;border-radius:5px;margin-right:10px;'>%s: %d원</li>",
                    menu.getImageName(), menu.getMenuName(), menu.getMenuName(), menu.getPrice()));
            } else {
                menuInfo.append(String.format("<li>%s: %d원</li>",
                    menu.getMenuName(), menu.getPrice()));
            }
        }
        menuInfo.append("</ul>");

        if (!toppings.isEmpty()) {
            menuInfo.append("<h5><strong>토핑</strong></h5><ul>");
            for (Topping topping : toppings) {
                if (topping.getImageName() != null && !topping.getImageName().isEmpty()) {
                    menuInfo.append(String.format("<li><img src='/image/%s' alt='%s' style='width:60px;height:40px;object-fit:cover;border-radius:5px;margin-right:10px;'>%s: %d원</li>",
                        topping.getImageName(), topping.getToppingName(), topping.getToppingName(), topping.getPrice()));
                } else {
                    menuInfo.append(String.format("<li>%s: %d원</li>",
                        topping.getToppingName(), topping.getPrice()));
                }
            }
            menuInfo.append("</ul>");
        }

        if (!sideDishes.isEmpty()) {
            menuInfo.append("<h5><strong>사이드 메뉴</strong></h5><ul>");
            for (SideDish sideDish : sideDishes) {
                if (sideDish.getImageName() != null && !sideDish.getImageName().isEmpty()) {
                    menuInfo.append(String.format("<li><img src='/image/%s' alt='%s' style='width:60px;height:40px;object-fit:cover;border-radius:5px;margin-right:10px;'>%s: %d원</li>",
                        sideDish.getImageName(), sideDish.getSideDishName(), sideDish.getSideDishName(), sideDish.getPrice()));
                } else {
                    menuInfo.append(String.format("<li>%s: %d원</li>",
                        sideDish.getSideDishName(), sideDish.getPrice()));
                }
            }
            menuInfo.append("</ul>");
        }
        return menuInfo.toString();
    }

    public String processOrder(String order) throws Exception {
        List<Menu> menus = menuService.getAvailable();
        List<Topping> toppings = toppingService.getAvailable();
        List<SideDish> sideDishes = sideDishService.getAvailable();

        StringBuilder menuInfo = new StringBuilder();
        menuInfo.append("# 메뉴판\n");
        for (Menu menu : menus) {
            menuInfo.append(String.format("- %s: %d원, 이미지: %s\n",
                menu.getMenuName(), menu.getPrice(), menu.getImageName()));
        }

        StringBuilder toppingInfo = new StringBuilder();
        if (!toppings.isEmpty()) {
            toppingInfo.append("\n# 토핑\n");
            for (Topping topping : toppings) {
                toppingInfo.append(String.format("- %s: %d원\n",
                    topping.getToppingName(), topping.getPrice()));
            }
        }

        StringBuilder sideDishInfo = new StringBuilder();
        if (!sideDishes.isEmpty()) {
            sideDishInfo.append("\n# 사이드 메뉴\n");
            for (SideDish sideDish : sideDishes) {
                sideDishInfo.append(String.format("- %s: %d원\n",
                    sideDish.getSideDishName(), sideDish.getPrice()));
            }
        }

        String strPrompt = String.format("""
            당신은 라멘 가게의 주문 접수 시스템입니다.
            아래 메뉴판과 규칙을 보고 고객의 주문을 분석하여 항상 JSON 배열(array) 형식으로 반환해주세요.

            %s%s%s

            # 규칙
            1. 주문이 하나여도 반드시 배열 안에 JSON 객체를 넣어주세요. 예: `[{"menuName":...}]`
            2. 추가 설명이나 주석 없이 순수한 JSON 배열 문자열만 반환해야 합니다.
            3. 각 주문 항목의 최종 가격(price)은 "메뉴 기본 가격 + 모든 토핑 가격 + 모든 사이드 메뉴 가격" 으로 계산해서 넣어주세요. 수량(quantity)은 가격 계산에 곱하지 않습니다.
            4. 메뉴판에 없는 메뉴는 주문받지 마세요.
            5. 메뉴명, 토핑명, 사이드메뉴명은 정확히 위에 나온 이름과 일치해야 합니다.
            6. 만약 고객이 주문 대신 메뉴판을 보여달라고 요청하면, `[{"action": "show_menu"}]` 라고 응답해야 합니다.

            # 예시 1 (단일 주문 + 토핑)
            고객 주문: 돈코츠라멘에 면 추가하고 차슈도 넣어주세요.
            JSON 응답:
            [
              {
                "menuName": "돈코츠라멘",
                "quantity": 1,
                "price": 10000,
                "imageName": "donkotsu.jpg",
                "extraNoodles": true,
                "tasteStrength": "보통",
                "toppings": ["차슈"],
                "sideDishes": []
              }
            ]

            # 예시 2 (메뉴판 조회)
            고객 주문: 메뉴판 좀 보여줄래?
            JSON 응답:
            [
              {"action": "show_menu"}
            ]

            # 고객 주문
            %s
            """, menuInfo.toString(), toppingInfo.toString(), sideDishInfo.toString(), order);

        Prompt prompt = Prompt.builder()
                .content(strPrompt)
                .build();

        String ramenOrderJson = chatClient.prompt(prompt)
                .options(ChatOptions.builder()
                        .build())
                .call()
                .content();

        log.info("DB 기반 주문 처리 완료: {}", ramenOrderJson);
        return ramenOrderJson;
    }
}
