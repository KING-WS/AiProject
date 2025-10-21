package edu.sm.app.service;

import edu.sm.app.dto.StudyLog;
import edu.sm.app.repository.StudyLogRepository;
import edu.sm.common.frame.SmService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StudyLogService implements SmService<StudyLog, Integer> {

    private final StudyLogRepository studyLogRepository;

    @Override
    public void register(StudyLog studyLog) throws Exception {
        studyLogRepository.insert(studyLog);
    }

    @Override
    public void modify(StudyLog studyLog) throws Exception {
        studyLogRepository.update(studyLog);
    }

    @Override
    public void remove(Integer integer) throws Exception {
        studyLogRepository.delete(integer);
    }

    @Override
    public StudyLog get(Integer integer) throws Exception {
        return studyLogRepository.select(integer);
    }

    @Override
    public List<StudyLog> get() throws Exception {
        return studyLogRepository.selectAll();
    }

    public List<StudyLog> findByDate(String date) throws Exception {
        return studyLogRepository.findByDate(date);
    }
}
