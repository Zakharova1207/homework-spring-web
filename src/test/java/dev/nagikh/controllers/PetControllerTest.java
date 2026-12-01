package dev.nagikh.controllers;

import dev.nagikh.Pet;
import dev.nagikh.Services.PetService;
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
class PetControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private PetService petService;
    @Autowired
    private JsonMapper objectMapper;

    @Test
    void shouldReturnExistingPet() throws Exception {
        Pet pet = new Pet();
        pet.setId(1L);
        pet.setName("Masha");
        pet.setUserId(22L);
        when(petService.get(1L)).thenReturn(ResponseEntity.ok(pet));
        mockMvc.perform(get("/api/pets/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Masha"))
                .andExpect(jsonPath("$.userId").value(22));
        verify(petService).get(1L);
    }

    @Test
    void successSavePet() throws Exception {
        Pet pet = new Pet();
        pet.setId(1L);
        pet.setName("Masha");
        pet.setUserId(22L);
        when(petService.save(any(Pet.class))).thenReturn(ResponseEntity.ok(pet));
        String createdPetJson = mockMvc.perform(post("/api/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(pet)))
                .andExpect(status().is(200))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Pet petResponse = objectMapper.readValue(createdPetJson, Pet.class);
        verify(petService).save(any(Pet.class));
        Assertions.assertEquals(pet.getName(), petResponse.getName());
        Assertions.assertEquals(pet.getUserId(), petResponse.getUserId());

        Assertions.assertDoesNotThrow(() -> petService.get(petResponse.getId()));
    }
}