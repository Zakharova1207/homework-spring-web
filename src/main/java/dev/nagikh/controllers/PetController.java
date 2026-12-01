package dev.nagikh.controllers;

import dev.nagikh.Pet;
import dev.nagikh.Services.PetService;
import dev.nagikh.exception.ResourceNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pets")
public class PetController {
    private final PetService petService;

    public PetController(PetService petService) {
        this.petService = petService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Pet> getPet(@PathVariable Long id) throws ResourceNotFoundException {
        return petService.get(id);
    }

    @PostMapping
    public ResponseEntity<Pet> savePet(@Valid @RequestBody Pet pet) throws ResourceNotFoundException {
        return petService.save(pet);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Pet> updatePet(@PathVariable Long id, @RequestBody Pet petDetails) throws ResourceNotFoundException {
        return petService.update(id, petDetails);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePet(@PathVariable Long id) throws ResourceNotFoundException {
        return petService.deletePet(id);
    }
}
