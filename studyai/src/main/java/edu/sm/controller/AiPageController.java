package edu.sm.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@Slf4j
public class AiPageController {

    @RequestMapping("/ai-db-order")
    public String aiDbOrder(Model model) {
        log.info("DB 기반 AI 주문 페이지 접근");
        return "ai-db-order";
    }
}
