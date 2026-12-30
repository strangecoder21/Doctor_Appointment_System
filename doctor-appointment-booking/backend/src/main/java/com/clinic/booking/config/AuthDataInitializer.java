package com.clinic.booking.config;

import com.clinic.booking.entity.AppUser;
import com.clinic.booking.repository.AppUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.time.LocalDateTime;

@Configuration
public class AuthDataInitializer {
 @Bean CommandLineRunner seedDemoUser(AppUserRepository users,PasswordEncoder encoder,
   @Value("${clinic.auth.demo-email}") String email,@Value("${clinic.auth.demo-password}") String password) {
  return args->{ if(users.count()==0) { AppUser user=new AppUser(); user.email=email; user.passwordHash=encoder.encode(password); user.fullName="Carewell patient"; user.role="PATIENT"; user.createdAt=LocalDateTime.now(); users.save(user); } };
 }
}
