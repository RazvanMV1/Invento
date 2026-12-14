package ro.invento.rest;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ro.invento.domain.Role;
import ro.invento.domain.User;
import ro.invento.infrastructure.repository.UserRepository;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;

    @Autowired
    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<User> findAll(
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) UUID storeId) {
        if (role != null) {
            return userRepository.findByRole(role);
        }
        if (storeId != null) {
            return userRepository.findByStoreId(storeId);
        }
        return userRepository.findAll();
    }

    @GetMapping("/{id}")
    public User findById(@PathVariable UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + id));
    }

    @PostMapping
    public ResponseEntity<User> create(@Valid @RequestBody User user) {
        if (userRepository.existsById(user.id())) {
            throw new IllegalStateException("User ID already exists: " + user.id());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(userRepository.save(user));
    }

    @PutMapping("/{id}")
    public User update(@PathVariable UUID id, @Valid @RequestBody User user) {
        if (!userRepository.existsById(id)) {
            throw new IllegalArgumentException("User not found: " + id);
        }
        return userRepository.save(new User(id, user.name(), user.role(), user.storeId()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        if (!userRepository.existsById(id)) {
            throw new IllegalArgumentException("User not found: " + id);
        }
        userRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
