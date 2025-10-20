package edu.sm.app.repository;

import edu.sm.app.dto.SideDish;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Mapper
public interface SideDishRepository {
    void insert(SideDish sideDish) throws Exception;
    void update(SideDish sideDish) throws Exception;
    void delete(Integer sideDishId) throws Exception;
    SideDish select(Integer sideDishId) throws Exception;
    List<SideDish> selectAll() throws Exception;
    List<SideDish> selectAvailable() throws Exception;
}
