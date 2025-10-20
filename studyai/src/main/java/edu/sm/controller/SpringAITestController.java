package edu.sm.controller;

import edu.sm.app.dto.CalendarEvent;
import edu.sm.app.dto.StudyPlan;
import edu.sm.app.dto.TimeBlock;
import edu.sm.app.service.CalendarEventService;
import edu.sm.app.service.StudyPlanService;
import edu.sm.app.service.TimeBlockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@Slf4j
@RequestMapping("/springaiTest")
@RequiredArgsConstructor
public class SpringAITestController {

    @Value("${app.url.adminserver}")
    String adminserver;

    private final StudyPlanService studyPlanService;
    private final CalendarEventService calendarEventService;
    private final TimeBlockService timeBlockService;
    String dir="springaiTest/";

    @RequestMapping("")
    public String main(Model model) {
        model.addAttribute("adminserver",adminserver);
        model.addAttribute("center",dir+"center");
        model.addAttribute("left",dir+"left");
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