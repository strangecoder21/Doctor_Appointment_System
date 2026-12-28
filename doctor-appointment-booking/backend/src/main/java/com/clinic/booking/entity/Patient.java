package com.clinic.booking.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="patient")
public class Patient {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(name="full_name") public String fullName;
 @Column(name="mobile_number") public String mobileNumber;
 public String email;
 public int age;
 public String gender;
 @Column(name="created_at") public LocalDateTime createdAt;
}
