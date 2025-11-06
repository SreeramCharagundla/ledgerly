package com.ledgerly.users;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

  record CreateUserRequest(@NotBlank String name, @Email String email) {}
  record UpdateUserRequest(@NotBlank String name, @Email String email) {}
  record PatchEmailRequest(@Email String email) {}
  record IdResponse(UUID id) {}

  private final UserRepository repo;
  public UserController(UserRepository repo) { this.repo = repo; }

  // List with paging: /api/v1/users?page=0&size=20&sort=name,asc
  @GetMapping
  public Page<User> list(Pageable pageable) {
    return repo.findAll(pageable);
  }

  @GetMapping("/count")
  public Map<String, Long> count() {
    return Map.of("count", repo.count());
  }

  @GetMapping("/{id}")
  public ResponseEntity<User> getOne(@PathVariable UUID id) {
    return repo.findById(id)
      .map(ResponseEntity::ok)
      .orElseGet(() -> ResponseEntity.notFound().build());
  }

  @GetMapping("/search")
  public ResponseEntity<User> byEmail(@RequestParam String email) {
    return repo.findByEmailIgnoreCase(email)
      .map(ResponseEntity::ok)
      .orElseGet(() -> ResponseEntity.notFound().build());
  }

  @PostMapping
  public ResponseEntity<?> create(@Valid @RequestBody CreateUserRequest req) {
    if (repo.existsByEmail(req.email())) {
      return ResponseEntity.status(409).body(Map.of("error", "Email already exists"));
    }
    var u = new User();
    u.setName(req.name());
    u.setEmail(req.email());
    u = repo.save(u);
    return ResponseEntity.ok(u);
  }

  @PutMapping("/{id}")
  public ResponseEntity<?> update(@PathVariable UUID id, @Valid @RequestBody UpdateUserRequest req) {
    var existing = repo.findById(id).orElse(null);
    if (existing == null) return ResponseEntity.notFound().build();

    // if email changes, enforce uniqueness
    if (!existing.getEmail().equalsIgnoreCase(req.email())
        && repo.existsByEmail(req.email())) {
      return ResponseEntity.status(409).body(Map.of("error", "Email already exists"));
    }
    existing.setName(req.name());
    existing.setEmail(req.email());
    return ResponseEntity.ok(repo.save(existing));
  }

  @PatchMapping("/{id}/email")
  public ResponseEntity<?> patchEmail(@PathVariable UUID id, @Valid @RequestBody PatchEmailRequest req) {
    var existing = repo.findById(id).orElse(null);
    if (existing == null) return ResponseEntity.notFound().build();
    if (req.email() == null || req.email().isBlank()) {
      return ResponseEntity.badRequest().body(Map.of("error", "email is required"));
    }
    if (!existing.getEmail().equalsIgnoreCase(req.email())
        && repo.existsByEmail(req.email())) {
      return ResponseEntity.status(409).body(Map.of("error", "Email already exists"));
    }
    existing.setEmail(req.email());
    return ResponseEntity.ok(repo.save(existing));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<?> delete(@PathVariable UUID id) {
    if (!repo.existsById(id)) return ResponseEntity.notFound().build();
    repo.deleteById(id);
    return ResponseEntity.noContent().build();
  }
}
