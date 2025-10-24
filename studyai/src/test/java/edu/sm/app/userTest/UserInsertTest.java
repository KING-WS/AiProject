package edu.sm.app.userTest;


import edu.sm.app.dto.Users;
import edu.sm.app.service.UsersService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Slf4j
class UserInsertTest {

    @Autowired
    UsersService userService;

    @Test
    void insertUserTest() throws Exception {
        String id = "id01";
        String pwd = "123";
        String name = "김남일";

        Users user = new Users();
        user.setUserId(id);
        user.setUserPwd(pwd);
        user.setUserName(name);


        userService.register(user);
        log.info("Inserted user: {}", user);
    }
}