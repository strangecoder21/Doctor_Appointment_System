package com.clinic.booking.service;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.net.URI;
import java.net.http.*;
import java.time.*;
import java.util.*;
@Component
public class WhatsAppWorker {
 private static final Logger log=LoggerFactory.getLogger(WhatsAppWorker.class);
 private final JdbcTemplate jdbc;
 private final ObjectMapper json;
 private final boolean enabled;
 private final String version, phoneId, token, recipient, template, language;
 private final HttpClient http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
 public WhatsAppWorker(JdbcTemplate jdbc,ObjectMapper json,
   @Value("${clinic.whatsapp.enabled:false}") boolean enabled,
   @Value("${clinic.whatsapp.version:}") String version,
   @Value("${clinic.whatsapp.phone-id:}") String phoneId,
   @Value("${clinic.whatsapp.token:}") String token,
   @Value("${clinic.whatsapp.recipient:}") String recipient,
   @Value("${clinic.whatsapp.template:}") String template,
   @Value("${clinic.whatsapp.language:en_US}") String language) {
  this.jdbc=jdbc; this.json=json; this.enabled=enabled; this.version=version; this.phoneId=phoneId;
  this.token=token; this.recipient=recipient; this.template=template; this.language=language;
  if(enabled && (!version.matches("v[0-9]+\\.[0-9]+") || !phoneId.matches("[0-9]+")
      || token.isBlank() || !recipient.matches("[0-9]{8,15}") || template.isBlank() || language.isBlank()))
   throw new IllegalStateException("WhatsApp notification settings are incomplete.");
 }
 private record Job(long id, String date, String time) {}
 @Scheduled(fixedDelayString="${clinic.whatsapp.poll-ms:5000}")
 public void poll() {
  if(!enabled) return;
  List<Job> jobs=jdbc.query("""
    SELECT id,appointment_date,start_time FROM notification_outbox
    WHERE attempts<5 AND ((state='PENDING' AND available_at<=UTC_TIMESTAMP(6))
     OR (state='SENDING' AND lease_until<UTC_TIMESTAMP(6))) ORDER BY id LIMIT 20
    """,(rs,n)->new Job(rs.getLong(1),rs.getString(2),rs.getString(3)),new Object[0]);
  for(Job job:jobs) {
   int claimed=jdbc.update("""
     UPDATE notification_outbox SET state='SENDING',attempts=attempts+1,
       lease_until=DATE_ADD(UTC_TIMESTAMP(6), INTERVAL 60 SECOND)
     WHERE id=? AND attempts<5 AND ((state='PENDING' AND available_at<=UTC_TIMESTAMP(6))
       OR (state='SENDING' AND lease_until<UTC_TIMESTAMP(6)))
     """,job.id());
   if(claimed==0) continue;
   try {
    Map<String,Object> body=Map.of("messaging_product","whatsapp","to",recipient,"type","template",
      "template",Map.of("name",template,"language",Map.of("code",language),"components",
       List.of(Map.of("type","body","parameters",List.of(
         Map.of("type","text","text",job.date()),Map.of("type","text","text",job.time()))))));
    HttpRequest request=HttpRequest.newBuilder(URI.create("https://graph.facebook.com/"+version+"/"+phoneId+"/messages"))
      .timeout(Duration.ofSeconds(15)).header("Authorization","Bearer "+token)
      .header("Content-Type","application/json").POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body))).build();
    HttpResponse<Void> response=http.send(request,HttpResponse.BodyHandlers.discarding());
    if(response.statusCode()<200 || response.statusCode()>=300) {
     failed(job.id()); log.warn("WhatsApp request rejected outbox={} http={}",job.id(),response.statusCode()); continue;
    }
    jdbc.update("UPDATE notification_outbox SET state='ACCEPTED',lease_until=NULL WHERE id=?",job.id());
    log.info("WhatsApp request accepted outbox={}",job.id());
   } catch(InterruptedException e) {
    Thread.currentThread().interrupt(); return;
   } catch(Exception e) {
    failed(job.id()); log.warn("WhatsApp request failed outbox={} type={}",job.id(),e.getClass().getSimpleName());
   }
  }
  jdbc.update("UPDATE notification_outbox SET state='FAILED',lease_until=NULL WHERE state='SENDING' AND attempts>=5 AND lease_until<UTC_TIMESTAMP(6)");
 }
 private void failed(long id) {
  jdbc.update("""
   UPDATE notification_outbox SET state=CASE WHEN attempts>=5 THEN 'FAILED' ELSE 'PENDING' END,
    available_at=DATE_ADD(UTC_TIMESTAMP(6), INTERVAL 60 SECOND),lease_until=NULL WHERE id=?
   """,id);
 }
}
