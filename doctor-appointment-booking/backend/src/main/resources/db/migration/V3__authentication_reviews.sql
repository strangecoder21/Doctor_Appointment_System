CREATE TABLE app_user (
 id BIGINT PRIMARY KEY AUTO_INCREMENT,
 email VARCHAR(254) NOT NULL UNIQUE,
 password_hash VARCHAR(100) NOT NULL,
 full_name VARCHAR(120) NOT NULL,
 role VARCHAR(30) NOT NULL,
 created_at DATETIME(6) NOT NULL
);

CREATE TABLE refresh_session (
 id BIGINT PRIMARY KEY AUTO_INCREMENT,
 user_id BIGINT NOT NULL,
 token_hash CHAR(64) NOT NULL UNIQUE,
 expires_at DATETIME(6) NOT NULL,
 created_at DATETIME(6) NOT NULL,
 FOREIGN KEY (user_id) REFERENCES app_user(id),
 INDEX ix_refresh_expiry (expires_at)
);

CREATE TABLE clinic_review (
 id BIGINT PRIMARY KEY AUTO_INCREMENT,
 patient_name VARCHAR(120) NOT NULL,
 rating TINYINT NOT NULL,
 comment VARCHAR(1000) NOT NULL,
 created_at DATETIME(6) NOT NULL,
 CHECK (rating BETWEEN 1 AND 5)
);

INSERT INTO clinic_review(patient_name,rating,comment,created_at) VALUES
 ('Ananya S.',5,'Warm, patient and incredibly clear throughout the consultation.',UTC_TIMESTAMP(6)),
 ('Meera K.',5,'The booking was simple and the doctor made me feel heard.',UTC_TIMESTAMP(6)),
 ('Riya P.',4,'A calm, thoughtful consultation with practical next steps.',UTC_TIMESTAMP(6));
