package edu.sm.app.service;

import edu.sm.app.dto.Topping;
import edu.sm.app.repository.ToppingRepository;
import edu.sm.common.frame.SmService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ToppingService implements SmService<Topping, Integer> {

    final ToppingRepository toppingRepository;

    @Override
    public void register(Topping topping) throws Exception {
        toppingRepository.insert(topping);
    }

    @Override
    public void modify(Topping topping) throws Exception {
        toppingRepository.update(topping);
    }

    @Override
    public void remove(Integer toppingId) throws Exception {
        toppingRepository.delete(toppingId);
    }

    @Override
    public List<Topping> get() throws Exception {
        return toppingRepository.selectAll();
    }

    @Override
    public Topping get(Integer toppingId) throws Exception {
        return toppingRepository.select(toppingId);
    }

    public List<Topping> getAvailable() throws Exception {
        return toppingRepository.selectAvailable();
    }
}
