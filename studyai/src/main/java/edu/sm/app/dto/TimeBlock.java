package edu.sm.app.dto;

import lombok.Data;

@Data
public class TimeBlock {
    private int id;
    private int studyPlanId;
    private String timeRange;
    private String activity;
    private String goal;
}
