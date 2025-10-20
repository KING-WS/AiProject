package edu.sm.controller;

import edu.sm.app.springai.service3.PdfService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@Controller
@Slf4j
@RequestMapping("/springaiTest")
@RequiredArgsConstructor // final 필드에 대한 생성자를 자동으로 생성
public class SpringAITestController {

    String dir="springaiTest/";

    private final PdfService pdfService; // PdfService 주입

    @RequestMapping("")
    public String main(Model model) {
        model.addAttribute("center",dir+"center");
        model.addAttribute("left",dir+"left");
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

}