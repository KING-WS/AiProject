package edu.sm.app.repository;

import edu.sm.app.dto.Menu;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Mapper
public interface MenuRepository {
    void insert(Menu menu) throws Exception;
    void update(Menu menu) throws Exception;
    void delete(Integer menuId) throws Exception;
    Menu select(Integer menuId) throws Exception;
    List<Menu> selectAll() throws Exception;
    List<Menu> selectByCategory(String category) throws Exception;
    List<Menu> selectAvailable() throws Exception;
}
