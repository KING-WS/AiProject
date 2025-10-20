package edu.sm.app.service;

import edu.sm.app.dto.SideDish;
import edu.sm.app.repository.SideDishRepository;
import edu.sm.common.frame.SmService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SideDishService implements SmService<SideDish, Integer> {

    final SideDishRepository sideDishRepository;

    @Override
    public void register(SideDish sideDish) throws Exception {
        sideDishRepository.insert(sideDish);
    }

    @Override
    public void modify(SideDish sideDish) throws Exception {
        sideDishRepository.update(sideDish);
    }

    @Override
    public void remove(Integer sideDishId) throws Exception {
        sideDishRepository.delete(sideDishId);
    }

    @Override
    public List<SideDish> get() throws Exception {
        return sideDishRepository.selectAll();
    }

    @Override
    public SideDish get(Integer sideDishId) throws Exception {
        return sideDishRepository.select(sideDishId);
    }

    public List<SideDish> getAvailable() throws Exception {
        return sideDishRepository.selectAvailable();
    }
}
