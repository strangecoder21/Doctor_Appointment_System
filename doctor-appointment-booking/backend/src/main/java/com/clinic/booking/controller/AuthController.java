package com.clinic.booking.controller;

import com.clinic.booking.service.AuthService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/auth")
public class AuthController {
 public record LoginRequest(@NotBlank @Email String email,@NotBlank String password) {}
 public record RefreshRequest(@NotBlank String refreshToken) {}
 private final AuthService auth;
 public AuthController(AuthService auth) { this.auth=auth; }
 @PostMapping("/login") public AuthService.AuthResponse login(@Valid @RequestBody LoginRequest request) { return auth.login(request.email(),request.password()); }
 @PostMapping("/refresh") public AuthService.AuthResponse refresh(@Valid @RequestBody RefreshRequest request) { return auth.refresh(request.refreshToken()); }
 @PostMapping("/logout") public void logout(@RequestBody(required=false) RefreshRequest request) { if(request!=null && request.refreshToken()!=null) auth.logout(request.refreshToken()); }
}
