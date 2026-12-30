package com.clinic.booking.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="clinic_review")
public class ClinicReview {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(name="patient_name",nullable=false,length=120) public String patientName;
 @Column(nullable=false) public byte rating;
 @Column(nullable=false,length=1000) public String comment;
 @Column(name="created_at",nullable=false) public LocalDateTime createdAt;
}
