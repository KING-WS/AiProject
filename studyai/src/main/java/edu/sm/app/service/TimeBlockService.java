package edu.sm.app.service;

import edu.sm.app.dto.TimeBlock;
import edu.sm.app.exception.TimeBlockOverlapException;
import edu.sm.app.repository.TimeBlockRepository;
import edu.sm.common.frame.SmService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TimeBlockService implements SmService<TimeBlock, Integer> {

    private final TimeBlockRepository timeBlockRepository;

    @Override
    public void register(TimeBlock timeBlock) throws Exception {
        validateNoOverlap(timeBlock);
        timeBlockRepository.insert(timeBlock);
    }

    @Override
    public void modify(TimeBlock timeBlock) throws Exception {
        validateNoOverlap(timeBlock);
        timeBlockRepository.update(timeBlock);
    }

    @Override
    public void remove(Integer integer) throws Exception {
        timeBlockRepository.delete(integer);
    }

    @Override
    public List<TimeBlock> get() throws Exception {
        return timeBlockRepository.selectAll();
    }

    @Override
    public TimeBlock get(Integer integer) throws Exception {
        return timeBlockRepository.select(integer);
    }

    // 시간 중복 검증 로직
    private void validateNoOverlap(TimeBlock newBlock) throws Exception {
        List<TimeBlock> existingBlocks = timeBlockRepository.findByStudyPlanId(newBlock.getStudyPlanId());
        LocalTime newStart = parseTime(newBlock.getTimeRange().split("~")[0]);
        LocalTime newEnd = parseTime(newBlock.getTimeRange().split("~")[1]);

        for (TimeBlock existingBlock : existingBlocks) {
            // 자기 자신과의 비교는 건너뜁니다 (수정 시).
            if (existingBlock.getId() == newBlock.getId()) {
                continue;
            }

            LocalTime existingStart = parseTime(existingBlock.getTimeRange().split("~")[0]);
            LocalTime existingEnd = parseTime(existingBlock.getTimeRange().split("~")[1]);

            // 중복 조건: (newStart < existingEnd) and (newEnd > existingStart)
            if (newStart.isBefore(existingEnd) && newEnd.isAfter(existingStart)) {
                throw new TimeBlockOverlapException("기존 시간표와 겹치는게 있습니다. 다시 수정해주세요");
            }
        }
    }

    private LocalTime parseTime(String time) {
        return LocalTime.parse(time);
    }
}
