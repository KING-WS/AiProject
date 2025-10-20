package edu.sm.app.service;


import edu.sm.app.dto.CalendarEvent;
import edu.sm.app.dto.TimeBlock;
import edu.sm.app.repository.CalendarRepository;
import edu.sm.app.repository.TimeBlockRepository;
import edu.sm.common.frame.SmService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TimeBlockService implements SmService<TimeBlock, Integer> {

    final TimeBlockRepository timeBlockRepository;
    @Override
    public void register(TimeBlock timeBlock) throws Exception {
        timeBlockRepository.insert(timeBlock);
    }

    @Override
    public void modify(TimeBlock timeBlock) throws Exception {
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
}
