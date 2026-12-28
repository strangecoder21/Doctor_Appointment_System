package com.clinic.booking;
import com.clinic.booking.service.NotificationOutbox;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import java.time.*;
import static org.mockito.Mockito.*;

class NotificationOutboxTest {
 private final JdbcTemplate jdbc=mock(JdbcTemplate.class);
 private final LocalDate date=LocalDate.of(2030,1,1);
 private final LocalTime time=LocalTime.of(17,0);
 @Test void disabledNotificationsDoNotQueue() {
  new NotificationOutbox(jdbc,false).enqueue(date,time);
  verifyNoInteractions(jdbc);
 }
 @Test void enabledNotificationsQueueOnlyScheduleDetails() {
  new NotificationOutbox(jdbc,true).enqueue(date,time);
  verify(jdbc).update(contains("INSERT INTO notification_outbox"),
    eq(java.sql.Date.valueOf(date)),eq(java.sql.Time.valueOf(time)));
 }
}
