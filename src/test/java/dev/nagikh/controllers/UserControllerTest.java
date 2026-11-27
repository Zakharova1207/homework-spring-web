package dev.nagikh.controllers;

import dev.nagikh.Services.UserService;
import dev.nagikh.User;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class UserControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private UserService userService;
    @Autowired
    private JsonMapper objectMapper;

    @Test
    void shouldReturnExistingUser() throws Exception {
        User user = new User();
        user.setId(1L);
        user.setName("Masha");
        user.setAge(10);
        user.setEmail("mail");
        when(userService.getUser(1L)).thenReturn(ResponseEntity.ok(user));
        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Masha"))
                .andExpect(jsonPath("$.age").value(10))
                .andExpect(jsonPath("$.email").value("mail"));
        verify(userService).getUser(1L);
    }

    @Test
    void successSaveUser() throws Exception {
        User user = new User();
        user.setId(1L);
        user.setName("Masha");
        user.setAge(10);
        user.setEmail("mail");
        when(userService.save(any(User.class))).thenReturn(ResponseEntity.ok(user));
        String createdUserJson = mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().is(200))
                .andReturn()
                .getResponse()
                .getContentAsString();

        User userResponse = objectMapper.readValue(createdUserJson, User.class);
        verify(userService).save(any(User.class));
        Assertions.assertEquals(user.getName(), userResponse.getName());
        Assertions.assertEquals(user.getAge(), userResponse.getAge());
        Assertions.assertEquals(user.getEmail(), userResponse.getEmail());
        Assertions.assertEquals(user.getPets(), userResponse.getPets());

        Assertions.assertDoesNotThrow(() -> userService.getUser(userResponse.getId()));
    }

    @Test
    void notValidFieldOfUser() throws Exception {
        User user = new User();
        user.setId(1L);
        user.setName("Masha");
        user.setAge(10);
        user.setEmail("");
        when(userService.save(any(User.class))).thenReturn(ResponseEntity.notFound().build());
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().is(400))
                .andReturn();
    }
}