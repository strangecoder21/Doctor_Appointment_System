package com.clinic.booking.entity;
import jakarta.persistence.*;
import java.time.*;
@Entity @Table(name="appointment")
public class Appointment {
 @Id @Column(length=36) public String id;
 @ManyToOne(optional=false) @JoinColumn(name="doctor_id") public Doctor doctor;
 @ManyToOne(optional=false) @JoinColumn(name="patient_id") public Patient patient;
 @Column(name="appointment_date") public LocalDate appointmentDate;
 @Column(name="start_time") public LocalTime startTime;
 @Column(name="end_time") public LocalTime endTime;
 @Enumerated(EnumType.STRING) @Column(columnDefinition="varchar(16)") public Status status;
 @Column(length=1000) public String reason;
 @Column(name="created_at") public LocalDateTime createdAt;
 @Column(name="updated_at") public LocalDateTime updatedAt;
}
