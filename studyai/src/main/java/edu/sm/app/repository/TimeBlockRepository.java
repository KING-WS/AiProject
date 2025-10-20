package edu.sm.app.repository;

import edu.sm.app.dto.TimeBlock;
import edu.sm.common.frame.SmRepository;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Mapper
public interface TimeBlockRepository extends SmRepository<TimeBlock, Integer> {
    public List<TimeBlock> findByStudyPlanId(@Param("studyPlanId") int studyPlanId);
}
