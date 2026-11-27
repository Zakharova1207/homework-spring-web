package dev.nagikh.Services;

import dev.nagikh.Pet;
import dev.nagikh.exception.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Objects;
import java.util.Optional;

@Service
public class PetService {
    private final UserService userService;
    private Long nextId = 1L;

    public PetService(UserService userService) {
        this.userService = userService;
    }

    public ResponseEntity<Pet> get(Long id) throws ResourceNotFoundException {
        var pet = getPet(id).orElseThrow(() -> new ResourceNotFoundException("Питомца не найдено"));
        return ResponseEntity.ok(pet);
    }

    public ResponseEntity<Pet> save(@RequestBody Pet pet) throws ResourceNotFoundException {
        if (pet.getId() != null) {
            throw new IllegalArgumentException("Id питомца должен быть передан");
        }
        if (pet.getUserId() == null || pet.getUserId() <= 0) {
            throw new IllegalArgumentException("Owner id должен быть заполнен");
        }
        var owner = userService.getUser(pet.getUserId());
        if (owner == null || owner.getBody() == null)
            throw new ResourceNotFoundException("Owner id должен быть заполнен");

        pet.setId(nextId++);
        owner.getBody().getPets().add(pet);
        return ResponseEntity.status(HttpStatus.CREATED).body(pet);
    }

    public ResponseEntity<Pet> update(@PathVariable Long id, @RequestBody Pet petDetails) throws ResourceNotFoundException {
        var foundPet = getPet(id);
        if (foundPet.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        petDetails.setId(id);
        var owner = userService.getUser(foundPet.get().getUserId());
        if (owner == null || owner.getBody() == null)
            throw new ResourceNotFoundException("Owner id должен быть заполнен");
        owner.getBody().getPets().set(owner.getBody().getPets().indexOf(foundPet.get()), petDetails);
        return ResponseEntity.ok(petDetails);
    }

    public ResponseEntity<Void> deletePet(Long id) throws ResourceNotFoundException {
        var foundPet = getPet(id);
        if (foundPet.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        var owner = userService.getUser(foundPet.get().getUserId());
        if (owner == null || owner.getBody() == null)
            throw new ResourceNotFoundException("Owner id должен быть заполнен");
        owner.getBody().getPets().remove(foundPet.get());

        return ResponseEntity.noContent().build();
    }

    private Optional<Pet> getPet(Long id) {
        return userService.getAllUsers().values().stream().flatMap(v -> v.getPets().stream()).filter(p -> Objects.equals(p.getId(), id)).findFirst();
    }
}
