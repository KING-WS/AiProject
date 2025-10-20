package edu.sm.app.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class StudyLog {
    private int id;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    public void error(String s, Exception e) {
    }
}
