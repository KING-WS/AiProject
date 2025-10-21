package edu.sm.app.service;

import edu.sm.app.dto.StudyPlan;
import edu.sm.app.dto.TimeBlock;
import edu.sm.app.repository.StudyPlanRepository;
import edu.sm.app.repository.TimeBlockRepository;
import edu.sm.app.springai.service2.AiServiceBeanOutputConverter;
import edu.sm.common.frame.SmService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StudyPlanService implements SmService<StudyPlan, Integer> {


    private final StudyPlanRepository studyPlanRepository;
    private final TimeBlockRepository timeBlockRepository;
    private final AiServiceBeanOutputConverter aiService; // AI 서비스 주입

    // AI를 통해 스터디 계획을 생성하고 DB에 저장하는 메소드
    public void generateAndSavePlan(String prompt) throws Exception {
        // AI에게 프롬프트를 전달하여 StudyPlan 리스트를 생성하도록 요청
        List<StudyPlan> plans = aiService.getStudyPlan(prompt);

        // AI가 생성한 각 계획을 DB에 저장
        for (StudyPlan plan : plans) {
            // register 메서드를 사용하여 StudyPlan과 TimeBlock을 함께 저장
            register(plan);
        }
    }

    // 모든 스터디 계획을 DB에서 조회하는 메소드
    public List<StudyPlan> getAllPlans() throws Exception {
        return studyPlanRepository.selectAll();
    }

    @Override
    @Transactional
    public void register(StudyPlan studyPlan) throws Exception {
        // 1. StudyPlan을 먼저 저장하여 ID를 생성
        studyPlanRepository.insert(studyPlan);
        
        // 2. TimeBlock이 있다면 각각에 studyPlanId를 설정하고 저장
        if (studyPlan.getTimeBlocks() != null && !studyPlan.getTimeBlocks().isEmpty()) {
            for (TimeBlock timeBlock : studyPlan.getTimeBlocks()) {
                timeBlock.setStudyPlanId(studyPlan.getId());
                timeBlockRepository.insert(timeBlock);
            }
        }
    }

    @Override
    public void modify(StudyPlan studyPlan) throws Exception {
        studyPlanRepository.update(studyPlan);
    }

    @Override
    public void remove(Integer integer) throws Exception {
        studyPlanRepository.delete(integer);
    }

    @Override
    public List<StudyPlan> get() throws Exception {
        return studyPlanRepository.selectAll();
    }

    @Override
    public StudyPlan get(Integer integer) throws Exception {
        // 1. DB에서 StudyPlan 데이터를 가져옵니다.
        StudyPlan studyPlan = studyPlanRepository.select(integer);

        // 2. StudyPlan이 존재하면 연관된 TimeBlock들을 조회합니다.
        if (studyPlan != null) {
            List<TimeBlock> timeBlocks = timeBlockRepository.findByStudyPlanId(integer);
            studyPlan.setTimeBlocks(timeBlocks);
            
            // 3. timeBlocks가 존재하면 정렬을 수행합니다.
            if (timeBlocks != null && !timeBlocks.isEmpty()) {
                timeBlocks.sort(new Comparator<TimeBlock>() {
                    @Override
                    public int compare(TimeBlock o1, TimeBlock o2) {
                        try {
                            // timeRange에서 시작 시간을 추출합니다 (예: "11:30~13:00" -> "11:30")
                            String startTime1 = o1.getTimeRange().split("~")[0];
                            String startTime2 = o2.getTimeRange().split("~")[0];
                            
                            // 문자열을 비교하여 오름차순으로 정렬합니다.
                            return startTime1.compareTo(startTime2);
                        } catch (Exception e) {
                            // timeRange 형식이 잘못된 경우를 대비한 예외 처리
                            return 0;
                        }
                    }
                });
            }
        }

        // 4. 정렬된 데이터가 포함된 StudyPlan 객체를 반환합니다.
        return studyPlan;
    }
}
