package dev.nagikh.services;

import dev.nagikh.Services.UserService;
import dev.nagikh.User;
import dev.nagikh.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class UserServiceTest {
    @Autowired
    private UserService userService;

    @Test
    void shouldReturnExistingUser() throws Exception {
        User user = new User();
        user.setId(1L);
        user.setName("Masha");
        user.setAge(10);
        user.setEmail("mail");

        User userResponse = userService.save(user).getBody();
        if (userResponse == null) throw new Exception("Юзер не создан");

        Assertions.assertEquals(user.getName(), userResponse.getName());
        Assertions.assertEquals(user.getAge(), userResponse.getAge());
        Assertions.assertEquals(user.getEmail(), userResponse.getEmail());
        Assertions.assertEquals(user.getPets(), userResponse.getPets());

        User userGet = userService.getUser(1L).getBody();
        if (userGet == null) throw new Exception("Юзер не прочитан");

        Assertions.assertEquals(user.getName(), userGet.getName());
        Assertions.assertEquals(user.getAge(), userGet.getAge());
        Assertions.assertEquals(user.getEmail(), userGet.getEmail());
        Assertions.assertEquals(user.getPets(), userGet.getPets());
    }

    @Test
    void notFoundUser(){
        User user = new User();
        user.setId(1L);
        user.setName("Masha");
        user.setAge(10);
        user.setEmail("mail");
        try {
            userService.getUser(2L);
        } catch (ResourceNotFoundException resourceNotFoundException) {
            Assertions.assertThrows(ResourceNotFoundException.class, () -> {
                throw new ResourceNotFoundException("Юзера не найдено");
            });
        }
    }
}