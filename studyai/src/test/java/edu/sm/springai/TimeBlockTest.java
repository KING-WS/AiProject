package edu.sm.springai;

import edu.sm.app.dto.StudyPlan;
import edu.sm.app.dto.TimeBlock;
import edu.sm.app.service.StudyPlanService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
public class TimeBlockTest {

    @Autowired
    private StudyPlanService studyPlanService;

    @Test
    @Rollback(false) // DB에서 직접 확인하기 위해 롤백 방지
    void registerStudyPlanWithTimeBlocksTest() throws Exception {
        // 1. 테스트용 TimeBlock 리스트 생성
        List<TimeBlock> timeBlocks = new ArrayList<>();
        TimeBlock timeBlock1 = new TimeBlock();
        timeBlock1.setTimeRange("09:00~11:00");
        timeBlock1.setActivity("미분 개념 복습");
        timeBlock1.setGoal("미분의 원리 이해");
        timeBlocks.add(timeBlock1);

        TimeBlock timeBlock2 = new TimeBlock();
        timeBlock2.setTimeRange("14:00~16:00");
        timeBlock2.setActivity("적분 문제 풀이");
        timeBlock2.setGoal("적분 공식 숙지");
        timeBlocks.add(timeBlock2);

        // 2. TimeBlock 리스트를 포함하는 StudyPlan 생성
        StudyPlan studyPlan = new StudyPlan();
        studyPlan.setTitle("수학 집중 공부");
        studyPlan.setStart("2025-11-10");
        studyPlan.setEnd("2025-11-10");
        studyPlan.setTimeBlocks(timeBlocks);

        // 3. 서비스를 통해 StudyPlan과 TimeBlock을 '함께' 저장
        studyPlanService.register(studyPlan);

        // 4. 저장된 StudyPlan을 ID로 다시 조회하여 검증
        StudyPlan foundStudyPlan = studyPlanService.get(studyPlan.getId());

        // 5. 검증: StudyPlan과 TimeBlock이 올바르게 저장 및 조회되는지 확인
        assertThat(foundStudyPlan).isNotNull();
        assertThat(foundStudyPlan.getTitle()).isEqualTo("수학 집중 공부");
        assertThat(foundStudyPlan.getStart()).isEqualTo("2025-11-10");
        assertThat(foundStudyPlan.getEnd()).isEqualTo("2025-11-10");
        assertThat(foundStudyPlan.getTimeBlocks()).isNotNull();
        assertThat(foundStudyPlan.getTimeBlocks()).hasSize(2);
        
        // 첫 번째 TimeBlock 검증
        TimeBlock foundTimeBlock1 = foundStudyPlan.getTimeBlocks().get(0);
        assertThat(foundTimeBlock1.getTimeRange()).isEqualTo("09:00~11:00");
        assertThat(foundTimeBlock1.getActivity()).isEqualTo("미분 개념 복습");
        assertThat(foundTimeBlock1.getGoal()).isEqualTo("미분의 원리 이해");
        assertThat(foundTimeBlock1.getStudyPlanId()).isEqualTo(studyPlan.getId());
        
        // 두 번째 TimeBlock 검증
        TimeBlock foundTimeBlock2 = foundStudyPlan.getTimeBlocks().get(1);
        assertThat(foundTimeBlock2.getTimeRange()).isEqualTo("14:00~16:00");
        assertThat(foundTimeBlock2.getActivity()).isEqualTo("적분 문제 풀이");
        assertThat(foundTimeBlock2.getGoal()).isEqualTo("적분 공식 숙지");
        assertThat(foundTimeBlock2.getStudyPlanId()).isEqualTo(studyPlan.getId());
    }
}
