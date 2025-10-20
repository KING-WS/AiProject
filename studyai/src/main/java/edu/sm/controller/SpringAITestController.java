package edu.sm.controller;

import edu.sm.app.dto.CalendarEvent;
import edu.sm.app.dto.StudyPlan;
import edu.sm.app.dto.TimeBlock;
import edu.sm.app.service.CalendarEventService;
import edu.sm.app.service.StudyPlanService;
import edu.sm.app.service.TimeBlockService;
import lombok.RequiredArgsConstructor;
import edu.sm.app.springai.service3.PdfService;
import lombok.RequiredArgsConstructor;
import edu.sm.app.dto.StudyLog;
import edu.sm.app.service.StudyLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.LocalDateTime;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@Controller
@Slf4j
@RequestMapping("/springaiTest")
@RequiredArgsConstructor
public class SpringAITestController {

    private final StudyLogService studyLogService;

    @Value("${app.url.adminserver}")
    String adminserver;

    private final StudyPlanService studyPlanService;
    private final CalendarEventService calendarEventService;
    private final TimeBlockService timeBlockService;
    String dir="springaiTest/";

    private final PdfService pdfService; // PdfService 주입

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

    @RequestMapping("/calendar")
    public String calendar(Model model) {
        model.addAttribute("left",dir+"left");
        model.addAttribute("center",dir+"calendar");
        return "index";
    }
    @RequestMapping("/pdf")
    public String pdf(Model model) {
        model.addAttribute("left",dir+"left");
        model.addAttribute("center",dir+"pdf");
        return "index";
    }

    @PostMapping("/pdf/upload")
    @ResponseBody
    public ResponseEntity<?> uploadPdf(@RequestParam("file") MultipartFile file) {
        try {
            String storedFilename = pdfService.store(file);
            // 클라이언트에게 저장된 파일 이름과 함께 성공 메시지를 반환
            return ResponseEntity.ok(Map.of("message", "파일 업로드 성공!", "filename", storedFilename));
        } catch (Exception e) {
            // 실패 시 에러 메시지를 반환
            return ResponseEntity.badRequest().body(Map.of("message", "파일 업로드 실패: " + e.getMessage()));
        }
    }

    @RequestMapping("/memo")
    public String memo(@RequestParam("id") Integer id, Model model) throws Exception {
        StudyPlan studyPlan = studyPlanService.get(id);
        model.addAttribute("studyPlan", studyPlan);
        model.addAttribute("left", dir + "left");
        model.addAttribute("center", dir + "memo");
        return "index";
    }

    @RequestMapping("/calendermemo")
    public String calendermemo(Model model) {
        model.addAttribute("left", dir + "left");
        model.addAttribute("center", dir + "calendermemo");
        return "index";
    }

    @PostMapping("/pdf/summarize")
    @ResponseBody
    public ResponseEntity<?> summarizePdf(@RequestParam("filename") String filename) {
        try {
            String summary = pdfService.summarize(filename);
            return ResponseEntity.ok(Map.of("summary", summary));
        } catch (Exception e) {
            log.error("PDF 요약 실패: {}", filename, e);
            return ResponseEntity.badRequest().body(Map.of("message", "PDF 요약 중 오류가 발생했습니다: " + e.getMessage()));
        }
    }

    @PostMapping("/update")
    public String update(StudyPlan plan) throws Exception {
        studyPlanService.modify(plan);
        return "redirect:/springaiTest";
    }

    @GetMapping("/delete")
    public String delete(Integer id) throws Exception {
        studyPlanService.remove(id);
        return "redirect:/springaiTest";
    }
    @PostMapping("/pdf/quiz")
    @ResponseBody
    public ResponseEntity<?> generateQuiz(@RequestParam("filename") String filename) {
        try {
            String quizJson = pdfService.generateQuiz(filename);
            return ResponseEntity.ok(Map.of("quiz", quizJson));
        } catch (Exception e) {
            log.error("PDF 퀴즈 생성 실패: {}", filename, e);
            return ResponseEntity.badRequest().body(Map.of("message", "PDF 퀴즈 생성 중 오류가 발생했습니다: " + e.getMessage()));
        }
    }

    @PostMapping("/pdf/ask")
    @ResponseBody
    public ResponseEntity<?> askQuestion(@RequestParam("filename") String filename, @RequestParam("question") String question) {
        try {
            String answer = pdfService.askQuestion(filename, question);
            return ResponseEntity.ok(Map.of("answer", answer));
        } catch (Exception e) {
            log.error("PDF 질문 답변 실패: {}", filename, e);
            return ResponseEntity.badRequest().body(Map.of("message", "질문 답변 중 오류가 발생했습니다: " + e.getMessage()));
        }
    }

    // CalendarEvent 수정
    @PostMapping("/updateEvent")
    public String updateEvent(CalendarEvent event) throws Exception {
        calendarEventService.modify(event);
        return "redirect:/springaiTest";
    }

    // CalendarEvent 삭제
    @GetMapping("/deleteEvent")
    public String deleteEvent(Integer id) throws Exception {
        calendarEventService.remove(id);
        return "redirect:/springaiTest";
    }

    // TimeBlock 추가
    @PostMapping("/addTimeBlock")
    public String addTimeBlock(@RequestParam("studyPlanId") Integer studyPlanId,
                              @RequestParam("timeRange") String timeRange,
                              @RequestParam("activity") String activity,
                              @RequestParam("goal") String goal) throws Exception {
        TimeBlock timeBlock = new TimeBlock();
        timeBlock.setStudyPlanId(studyPlanId);
        timeBlock.setTimeRange(timeRange);
        timeBlock.setActivity(activity);
        timeBlock.setGoal(goal);
        timeBlockService.register(timeBlock);
        return "redirect:/springaiTest/memo?id=" + studyPlanId;
    }

    // TimeBlock 수정
    @PostMapping("/updateTimeBlock")
    public String updateTimeBlock(@RequestParam("id") Integer id,
                                 @RequestParam("studyPlanId") Integer studyPlanId,
                                 @RequestParam("timeRange") String timeRange,
                                 @RequestParam("activity") String activity,
                                 @RequestParam("goal") String goal) throws Exception {
        TimeBlock timeBlock = new TimeBlock();
        timeBlock.setId(id);
        timeBlock.setStudyPlanId(studyPlanId);
        timeBlock.setTimeRange(timeRange);
        timeBlock.setActivity(activity);
        timeBlock.setGoal(goal);
        timeBlockService.modify(timeBlock);
        return "redirect:/springaiTest/memo?id=" + studyPlanId;
    }

    // TimeBlock 삭제
    @GetMapping("/deleteTimeBlock")
    public String deleteTimeBlock(@RequestParam("id") Integer id,
                                 @RequestParam("studyPlanId") Integer studyPlanId) throws Exception {
        timeBlockService.remove(id);
        return "redirect:/springaiTest/memo?id=" + studyPlanId;
    }
}