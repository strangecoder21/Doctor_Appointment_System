CREATE TABLE notification_outbox (
 id BIGINT PRIMARY KEY AUTO_INCREMENT,
 appointment_date DATE NOT NULL,
 start_time TIME NOT NULL,
 state VARCHAR(16) NOT NULL DEFAULT 'PENDING',
 attempts INT NOT NULL DEFAULT 0,
 available_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 lease_until DATETIME(6),
 created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 CHECK (state IN ('PENDING','SENDING','ACCEPTED','FAILED')),
 INDEX ix_notification_pending (state, available_at)
);
