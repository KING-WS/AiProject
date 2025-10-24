package edu.sm.app.service;


import edu.sm.app.dto.Users;
import edu.sm.app.repository.UsersRepository;
import edu.sm.common.frame.SmService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsersService implements SmService<Users, String> {

    final UsersRepository userRepository ;


    @Override
    public void register(Users users) throws Exception {
        userRepository.insert(users);
    }

    @Override
    public void modify(Users users) throws Exception {
        userRepository.update(users);
    }

    @Override
    public void remove(String string) throws Exception {
        userRepository.delete(string);
    }

    @Override
    public List<Users> get() throws Exception {
        return userRepository.selectAll();
    }

    @Override
    public Users get(String string) throws Exception {
        return userRepository.select(string);
    }
}