package dev.nagikh.Services;

import dev.nagikh.User;
import dev.nagikh.exception.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.HashMap;

@Service
public class UserService {
    private final HashMap<Long, User> users = new HashMap<>();
    private Long nextId = 1L;

    public ResponseEntity<User> getUser(Long id) throws ResourceNotFoundException {
        User user = users.get(id);
        if (user == null)
            throw new ResourceNotFoundException("Юзера не найдено");
        else return ResponseEntity.ok(user);
    }

    public ResponseEntity<User> save(@RequestBody User user) {
        user.setId(nextId++);
        users.put(user.getId(), user);
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    public ResponseEntity<User> updateUser(@PathVariable Long id, @RequestBody User userDetails) throws ResourceNotFoundException {
        if (!users.containsKey(id)) {
            return ResponseEntity.notFound().build();
        }

        var saved = getUser(id);
        userDetails.setId(id);

        if (saved == null || saved.getBody() == null)
            throw new ResourceNotFoundException("Owner id должен быть заполнен");

        userDetails.setPets(saved.getBody().getPets());
        users.put(id, userDetails);
        return ResponseEntity.ok(userDetails);
    }

    public ResponseEntity<Void> deleteUser(Long id){
        if (!users.containsKey(id)) {
            return ResponseEntity.notFound().build();
        }

        users.remove(id);
        return ResponseEntity.noContent().build();
    }

    public HashMap<Long, User> getAllUsers(){
        return users;
    }
}
