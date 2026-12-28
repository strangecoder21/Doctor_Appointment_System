package com.clinic.booking.entity;
import jakarta.persistence.*;
import java.time.LocalTime;
@Entity @Table(name="doctor")
public class Doctor {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(name="name") public String name;
 public String specialization;
 @Column(name="availability_start") public LocalTime availabilityStart;
 @Column(name="availability_end") public LocalTime availabilityEnd;
 @Column(name="slot_duration") public int slotDuration;
}
