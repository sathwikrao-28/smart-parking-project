package com.smartparking.controller;

import com.smartparking.dto.AuthResponse;
import com.smartparking.dto.LoginRequest;
import com.smartparking.dto.RegisterRequest;
import com.smartparking.model.User;
import com.smartparking.model.UserRole;
import com.smartparking.repo.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class AuthController {
  private final UserRepository userRepo;

  public AuthController(UserRepository userRepo) {
    this.userRepo = userRepo;
  }

  @PostMapping("/register")
  public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
    if (request.email() == null || request.email().isBlank()) {
      return ResponseEntity.badRequest().build();
    }
    if (userRepo.findByEmail(request.email()).isPresent()) {
      return ResponseEntity.status(409).build();
    }
    User user = new User(request.name(), request.email(), request.password(), UserRole.USER);
    userRepo.save(user);
    return ResponseEntity.ok(new AuthResponse(user.getId(), user.getName(), user.getEmail(), user.getRole().name()));
  }

  @PostMapping("/login")
  public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
    return userRepo.findByEmail(request.email())
      .filter(u -> u.getPassword().equals(request.password()) && u.getRole() == UserRole.USER)
      .map(u -> ResponseEntity.ok(new AuthResponse(u.getId(), u.getName(), u.getEmail(), u.getRole().name())))
      .orElse(ResponseEntity.status(401).build());
  }
}
