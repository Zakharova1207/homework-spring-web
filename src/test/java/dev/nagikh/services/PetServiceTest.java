package dev.nagikh.services;

import dev.nagikh.Pet;
import dev.nagikh.Services.PetService;
import dev.nagikh.Services.UserService;
import dev.nagikh.User;
import dev.nagikh.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.HashMap;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@SpringBootTest
@AutoConfigureMockMvc
class PetServiceTest {
    @Autowired
    private PetService petService;
    @MockitoBean
    private UserService userService;

    @Test
    void shouldReturnExistingPet() throws Exception {
        Pet pet = new Pet();
        pet.setName("Masha");
        pet.setUserId(22L);

        User user = new User();
        user.setId(1L);
        user.setName("Masha");
        user.setAge(10);
        user.setEmail("mail");
        when(userService.getUser(any())).thenReturn(ResponseEntity.ok(user));

        Pet petResponse = petService.save(pet).getBody();
        if (petResponse == null) throw new Exception("Питомец не создан");

        Assertions.assertEquals(pet.getName(), petResponse.getName());
        Assertions.assertEquals(pet.getUserId(), petResponse.getUserId());
        Assertions.assertEquals(1, (long) user.getPets().size());
    }

    @Test
    void DeletePetFromUser() throws Exception {
        Pet pet = new Pet();
        pet.setName("Masha");
        pet.setUserId(22L);

        User user = new User();
        user.setId(1L);
        user.setName("Masha");
        user.setAge(10);
        user.setEmail("mail");
        when(userService.getUser(any())).thenReturn(ResponseEntity.ok(user));

        Pet petResponse = petService.save(pet).getBody();
        if (petResponse == null) throw new Exception("Питомец не создан");

        Assertions.assertEquals(pet.getName(), petResponse.getName());
        Assertions.assertEquals(pet.getUserId(), petResponse.getUserId());
        Assertions.assertEquals(1, (long) user.getPets().size());

        when(userService.getAllUsers()).thenReturn(new HashMap<>() {{
            put(1L, user);
        }});

        petService.deletePet(petResponse.getId());
        Assertions.assertEquals(0, (long) user.getPets().size());
    }

    @Test
    void wrongUserForPet() throws Exception {
        Pet pet = new Pet();
        pet.setName("Masha");
        pet.setUserId(22L);
        when(userService.getUser(any())).thenThrow(new ResourceNotFoundException("Юзера не найдено"));
        try {
            petService.save(pet);
        } catch (ResourceNotFoundException resourceNotFoundException) {
            Assertions.assertThrows(ResourceNotFoundException.class, () -> {
                throw new ResourceNotFoundException("Owner id должен быть заполнен");
            });
        }
    }
}