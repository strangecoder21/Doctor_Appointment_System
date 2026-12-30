package com.clinic.booking.service;

import com.clinic.booking.entity.*;
import com.clinic.booking.repository.*;
import com.clinic.booking.exception.InvalidRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.*;
import java.util.*;

@Service
public class AuthService {
 public record AuthResponse(String accessToken,String refreshToken,long expiresInSeconds,UserView user) {}
 public record UserView(String email,String name,String role) {}
 private final AppUserRepository users; private final RefreshSessionRepository sessions;
 private final PasswordEncoder passwords; private final JwtService jwt;
 public AuthService(AppUserRepository users,RefreshSessionRepository sessions,PasswordEncoder passwords,JwtService jwt) {
  this.users=users; this.sessions=sessions; this.passwords=passwords; this.jwt=jwt;
 }
 @Transactional
 public AuthResponse login(String email,String password) {
  AppUser user=users.findByEmailIgnoreCase(email.trim()).orElseThrow(()->new InvalidRequest("Email or password is incorrect."));
  if(!passwords.matches(password,user.passwordHash)) throw new InvalidRequest("Email or password is incorrect.");
  return tokens(user);
 }
 @Transactional
 public AuthResponse refresh(String token) {
  RefreshSession session=sessions.findByTokenHash(hash(token)).orElseThrow(()->new InvalidRequest("Your session has expired. Please log in again."));
  if(session.expiresAt.isBefore(LocalDateTime.now())) { sessions.delete(session); throw new InvalidRequest("Your session has expired. Please log in again."); }
  AppUser user=session.user; sessions.delete(session); return tokens(user);
 }
 @Transactional public void logout(String token) { sessions.findByTokenHash(hash(token)).ifPresent(sessions::delete); }
 private AuthResponse tokens(AppUser user) {
  String refresh=Base64.getUrlEncoder().withoutPadding().encodeToString(random(32));
  RefreshSession session=new RefreshSession(); session.user=user; session.tokenHash=hash(refresh);
  session.createdAt=LocalDateTime.now(); session.expiresAt=session.createdAt.plusSeconds(jwt.tokenSeconds()); sessions.save(session);
  return new AuthResponse(jwt.issue(user.email,user.role),refresh,jwt.tokenSeconds(),new UserView(user.email,user.fullName,user.role));
 }
 private byte[] random(int bytes) { byte[] value=new byte[bytes]; new SecureRandom().nextBytes(value); return value; }
 private String hash(String value) { try { byte[] digest=MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)); return HexFormat.of().formatHex(digest); } catch(NoSuchAlgorithmException e) { throw new IllegalStateException(e); } }
}
