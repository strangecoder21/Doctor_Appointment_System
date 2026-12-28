package com.clinic.booking;
import com.clinic.booking.entity.Doctor;
import com.clinic.booking.service.BookingService;
import org.junit.jupiter.api.Test;
import java.time.*;
import static org.assertj.core.api.Assertions.assertThat;
class SlotGenerationTest {
 @Test void generatesEightHalfHourSlots() {
  Doctor d=new Doctor(); d.availabilityStart=LocalTime.of(17,0); d.availabilityEnd=LocalTime.of(21,0); d.slotDuration=30;
  BookingService service=new BookingService(null,null,null,null,"UTC",null);
  assertThat(service.times(d)).hasSize(8).first().isEqualTo(LocalTime.of(17,0));
  assertThat(service.times(d)).last().isEqualTo(LocalTime.of(20,30));
 }
}
