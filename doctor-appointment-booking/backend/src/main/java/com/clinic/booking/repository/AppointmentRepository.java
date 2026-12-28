package com.clinic.booking.repository;
import com.clinic.booking.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
public interface AppointmentRepository extends JpaRepository<Appointment,String> {}
