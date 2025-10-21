package edu.sm.controller;

import edu.sm.app.dto.StudyLog;
import edu.sm.app.service.StudyLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Slf4j
public class StudyLogController {

    private final StudyLogService studyLogService;

    @GetMapping("/study-logs")
    public List<Map<String, Object>> getStudyLogs() throws Exception {
        List<StudyLog> allLogs = studyLogService.get();
        if (allLogs == null || allLogs.isEmpty()) {
            return new ArrayList<>();
        }

        Map<LocalDate, Long> dailyTotals = new LinkedHashMap<>();
        for (StudyLog log : allLogs) {
            try {
                LocalDate date = log.getStartTime().toLocalDate();
                long duration = Duration.between(log.getStartTime(), log.getEndTime()).toMillis();
                dailyTotals.merge(date, duration, Long::sum);
            } catch (Exception e) {
                log.error("Error processing study log: " + log, e);
            }
        }

        List<Map<String, Object>> calendarEvents = new ArrayList<>();
        for (Map.Entry<LocalDate, Long> entry : dailyTotals.entrySet()) {
            LocalDate date = entry.getKey();
            long totalMillis = entry.getValue();

            long hours = TimeUnit.MILLISECONDS.toHours(totalMillis);
            long minutes = TimeUnit.MILLISECONDS.toMinutes(totalMillis) % 60;

            Map<String, Object> event = new LinkedHashMap<>();
            event.put("title", String.format("총 학습: %d시간 %d분", hours, minutes));
            event.put("start", date.toString());
            event.put("allDay", true); // Mark as an all-day event

            calendarEvents.add(event);
        }

        return calendarEvents;
    }

    @GetMapping("/study-logs/by-date")
    public List<StudyLog> getStudyLogsByDate(@RequestParam("date") String date) throws Exception {
        return studyLogService.findByDate(date);
    }
}
