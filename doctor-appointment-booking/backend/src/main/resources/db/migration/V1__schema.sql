CREATE TABLE doctor (
 id BIGINT PRIMARY KEY AUTO_INCREMENT,
 name VARCHAR(120) NOT NULL,
 specialization VARCHAR(120) NOT NULL,
 availability_start TIME NOT NULL,
 availability_end TIME NOT NULL,
 slot_duration INT NOT NULL,
 CHECK (slot_duration > 0 AND availability_end > availability_start)
);
CREATE TABLE patient (
 id BIGINT PRIMARY KEY AUTO_INCREMENT,
 full_name VARCHAR(120) NOT NULL,
 mobile_number VARCHAR(25) NOT NULL,
 email VARCHAR(254) NOT NULL,
 age INT NOT NULL,
 gender VARCHAR(40),
 created_at DATETIME(6) NOT NULL,
 CHECK (age BETWEEN 0 AND 120),
 INDEX ix_patient_name (full_name),
 INDEX ix_patient_mobile (mobile_number)
);
CREATE TABLE appointment (
 id VARCHAR(36) PRIMARY KEY,
 doctor_id BIGINT NOT NULL,
 patient_id BIGINT NOT NULL,
 appointment_date DATE NOT NULL,
 start_time TIME NOT NULL,
 end_time TIME NOT NULL,
 status VARCHAR(16) NOT NULL,
 reason VARCHAR(1000) NOT NULL,
 created_at DATETIME(6) NOT NULL,
 updated_at DATETIME(6) NOT NULL,
 FOREIGN KEY (doctor_id) REFERENCES doctor(id),
 FOREIGN KEY (patient_id) REFERENCES patient(id),
 CHECK (status IN ('BOOKED','COMPLETED','CANCELLED')),
 CHECK (end_time > start_time),
 INDEX ix_appointment_schedule (doctor_id, appointment_date, start_time),
 INDEX ix_appointment_date (appointment_date, status)
);
CREATE TABLE slot_reservation (
 doctor_id BIGINT NOT NULL,
 appointment_date DATE NOT NULL,
 start_time TIME NOT NULL,
 appointment_id VARCHAR(36) NOT NULL UNIQUE,
 PRIMARY KEY (doctor_id, appointment_date, start_time),
 FOREIGN KEY (doctor_id) REFERENCES doctor(id),
 FOREIGN KEY (appointment_id) REFERENCES appointment(id)
);
CREATE TABLE admin_account (
 id BIGINT PRIMARY KEY AUTO_INCREMENT,
 username VARCHAR(100) NOT NULL UNIQUE,
 password VARCHAR(100) NOT NULL,
 role VARCHAR(30) NOT NULL
);
INSERT INTO doctor(name,specialization,availability_start,availability_end,slot_duration)
VALUES ('Dr. Avery Morgan','General Medicine','17:00:00','21:00:00',30);
