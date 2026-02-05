package com.smartparking.controller;

import com.smartparking.dto.AuthResponse;
import com.smartparking.dto.LoginRequest;
import com.smartparking.model.UserRole;
import com.smartparking.repo.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AdminAuthController {
  private final UserRepository userRepo;

  public AdminAuthController(UserRepository userRepo) {
    this.userRepo = userRepo;
  }

  @PostMapping("/admin/login")
  public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
    return userRepo.findByEmail(request.email())
      .filter(u -> u.getPassword().equals(request.password()) && u.getRole() == UserRole.ADMIN)
      .map(u -> ResponseEntity.ok(new AuthResponse(u.getId(), u.getName(), u.getEmail(), u.getRole().name())))
      .orElse(ResponseEntity.status(401).build());
  }
}
