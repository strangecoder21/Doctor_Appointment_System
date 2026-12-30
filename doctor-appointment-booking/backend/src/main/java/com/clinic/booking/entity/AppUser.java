package com.clinic.booking.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="app_user")
public class AppUser {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false,unique=true,length=254) public String email;
 @Column(name="password_hash",nullable=false,length=100) public String passwordHash;
 @Column(name="full_name",nullable=false,length=120) public String fullName;
 @Column(nullable=false,length=30) public String role;
 @Column(name="created_at",nullable=false) public LocalDateTime createdAt;
}
