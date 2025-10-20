package edu.sm.app.repository;

import edu.sm.app.dto.StudyLog;
import java.util.List;
import edu.sm.common.frame.SmRepository;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Repository
@Mapper
public interface StudyLogRepository extends SmRepository<StudyLog, Integer> {
    List<StudyLog> findByDate(String date);
}
