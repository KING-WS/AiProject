package edu.sm.app.repository;

import edu.sm.app.dto.Topping;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Mapper
public interface ToppingRepository  {
    void insert(Topping topping) throws Exception;
    void update(Topping topping) throws Exception;
    void delete(Integer toppingId) throws Exception;
    Topping select(Integer toppingId) throws Exception;
    List<Topping> selectAll() throws Exception;
    List<Topping> selectAvailable() throws Exception;
}
