package edu.sm.controller;

import edu.sm.app.springai.service3.AiImageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/study")
@Slf4j
@RequiredArgsConstructor
public class StudyController {

    private final AiImageService aiImageService;

    @PostMapping("/check")
    public Map<String, String> checkStudyStatus(
            @RequestParam(value = "attach") MultipartFile attach) throws IOException {

        if (attach == null || !attach.getContentType().contains("image/")) {
            return Map.of("status", "NO_IMAGE");
        }

        String prompt = "Is the person in this image studying? Look for cues like looking at a book or screen, writing, and being seated at a desk. Respond with only 'STUDYING' or 'NOT_STUDYING'.";
        String analysisResult = aiImageService.imageAnalysis2(prompt, attach.getContentType(), attach.getBytes());
        log.info("AI Response: {}", analysisResult);

        String status = "ANALYSIS_NEGATIVE";
        if (analysisResult != null && analysisResult.trim().equals("STUDYING")) {
            status = "ANALYSIS_POSITIVE";
        }

        return Map.of("status", status);
    }
}
