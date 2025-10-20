package edu.sm.controller;

import edu.sm.app.dto.StudyLog;
import edu.sm.app.service.StudyLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.LocalDateTime;

@Controller
@Slf4j
@RequestMapping("/springaiTest")
@RequiredArgsConstructor
public class SpringAITestController {

    private final StudyLogService studyLogService;

    @Value("${app.url.adminserver}")
    String adminserver;

    String dir="springaiTest/";

    @RequestMapping("")
    public String main(Model model) {
        model.addAttribute("adminserver",adminserver);
        model.addAttribute("center",dir+"center");
        model.addAttribute("left",dir+"left");
        return "index";
    }

    @PostMapping("/saveStudy")
    @ResponseBody
    public ResponseEntity<String> saveStudy(@RequestParam("elapsedTime") long elapsedTime) {
        try {
            StudyLog studyLog = new StudyLog();
            LocalDateTime endTime = LocalDateTime.now();
            LocalDateTime startTime = endTime.minusNanos(elapsedTime * 1_000_000);

            studyLog.setStartTime(startTime);
            studyLog.setEndTime(endTime);

            studyLogService.register(studyLog);
            return ResponseEntity.ok("학습 시간이 저장되었습니다.");
        } catch (Exception e) {
            log.error("Error saving study time", e);
            return ResponseEntity.internalServerError().body("저장 중 오류가 발생했습니다.");
        }
    }

    @RequestMapping("/studyCalendar")
    public String studyCalendar(Model model) {
        model.addAttribute("left",dir+"left");
        model.addAttribute("center","springaiTest/studyCalendar");
        return "index";
    }


    @RequestMapping("/ai1")
    public String ai1(Model model) {
        model.addAttribute("left",dir+"left");
        model.addAttribute("center",dir+"ai1");
        return "index";
    }
    @RequestMapping("/ai2")
    public String ai2(Model model) {
        model.addAttribute("adminserver",adminserver);
        model.addAttribute("left",dir+"left");
        model.addAttribute("center",dir+"ai2");
        return "index";
    }
    @RequestMapping("/ai3")
    public String ai3(Model model) {
        model.addAttribute("left",dir+"left");
        model.addAttribute("center",dir+"ai3");
        return "index";
    }
    @RequestMapping("/ai4")
    public String ai4(Model model) {
        model.addAttribute("left",dir+"left");
        model.addAttribute("center",dir+"ai4");
        return "index";
    }
    @RequestMapping("/ai5")
    public String ai5(Model model) {
        model.addAttribute("left",dir+"left");
        model.addAttribute("center",dir+"ai5");
        return "index";
    }

}