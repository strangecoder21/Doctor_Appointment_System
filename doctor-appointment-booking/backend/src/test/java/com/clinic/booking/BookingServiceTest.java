package com.clinic.booking;
import com.clinic.booking.dto.BookingRequest;
import com.clinic.booking.entity.*;
import com.clinic.booking.exception.*;
import com.clinic.booking.repository.*;
import com.clinic.booking.service.BookingService;
import org.junit.jupiter.api.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.dao.DuplicateKeyException;
import java.time.*;
import java.util.Optional;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;

class BookingServiceTest {
 private final DoctorRepository doctors=mock(DoctorRepository.class);
 private final PatientRepository patients=mock(PatientRepository.class);
 private final AppointmentRepository appointments=mock(AppointmentRepository.class);
 private final JdbcTemplate jdbc=mock(JdbcTemplate.class);
 private final BookingService service=new BookingService(doctors,patients,appointments,jdbc,"UTC",mock(com.clinic.booking.service.NotificationOutbox.class));
 @BeforeEach void setup() {
  Doctor d=new Doctor(); d.id=1L; d.name="Test doctor";
  d.availabilityStart=LocalTime.of(17,0); d.availabilityEnd=LocalTime.of(21,0); d.slotDuration=30;
  when(doctors.findById(1L)).thenReturn(Optional.of(d));
 }
 private BookingRequest request(LocalTime time) {
  return new BookingRequest(1L,LocalDate.now(ZoneOffset.UTC).plusDays(1),time,
   "Test Patient","+12345678901","test@example.test",30,null,"Consultation");
 }
 @Test void rejectsTimesOutsideSlotGrid() {
  assertThatThrownBy(()->service.book(request(LocalTime.of(17,15)))).isInstanceOf(InvalidRequest.class);
  verifyNoInteractions(patients,appointments,jdbc);
 }
 @Test void translatesDuplicateReservation() {
  when(jdbc.update(anyString(),any(Object[].class))).thenThrow(new DuplicateKeyException("duplicate"));
  assertThatThrownBy(()->service.book(request(LocalTime.of(17,0)))).isInstanceOf(BookingConflict.class);
 }
}
