package com.clinic.booking;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import static org.assertj.core.api.Assertions.assertThat;
@Testcontainers(disabledWithoutDocker=true)
@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT)
class BookingIntegrationTest {
 @Container static MySQLContainer<?> mysql=new MySQLContainer<>("mysql:8.4");
 @DynamicPropertySource static void database(DynamicPropertyRegistry r) {
  r.add("clinic.whatsapp.enabled",()->false);
  r.add("spring.datasource.url",mysql::getJdbcUrl);
  r.add("spring.datasource.username",mysql::getUsername);
  r.add("spring.datasource.password",mysql::getPassword);
 }
 @Autowired TestRestTemplate http;
 @Test void simultaneousRequestsHaveOneWinnerAndCancellationReleasesSlot() throws Exception {
  int count=12;
  ExecutorService pool=Executors.newFixedThreadPool(count);
  CountDownLatch ready=new CountDownLatch(count), start=new CountDownLatch(1);
  String date=LocalDate.now(ZoneOffset.UTC).plusDays(10).toString();
  Map<String,Object> request=Map.of("doctorId",1,"date",date,"startTime","17:00:00","name","Test Patient",
   "mobile","+12345678901","email","patient@example.test","age",30,"reason","Consultation");
  List<Future<ResponseEntity<String>>> futures=new ArrayList<>();
  try {
   for(int i=0;i<count;i++) futures.add(pool.submit(()->{
    ready.countDown(); if(!start.await(20,TimeUnit.SECONDS)) throw new IllegalStateException("Start timeout");
    return http.postForEntity("/api/appointments",request,String.class);
   }));
   assertThat(ready.await(20,TimeUnit.SECONDS)).isTrue(); start.countDown();
   List<ResponseEntity<String>> responses=new ArrayList<>();
   for(var f:futures) responses.add(f.get(40,TimeUnit.SECONDS));
   assertThat(responses.stream().filter(r->r.getStatusCode().value()==201).count()).isEqualTo(1);
   assertThat(responses.stream().filter(r->r.getStatusCode().value()==409).count()).isEqualTo(count-1);
   var winner=responses.stream().filter(r->r.getStatusCode().value()==201).findFirst().orElseThrow();
   String id=new com.fasterxml.jackson.databind.ObjectMapper().readTree(winner.getBody()).get("bookingId").asText();
   assertThat(http.postForEntity("/api/appointments/"+id+"/cancel",null,String.class).getStatusCode().value()).isEqualTo(200);
   assertThat(http.postForEntity("/api/appointments",request,String.class).getStatusCode().value()).isEqualTo(201);
  } finally { start.countDown(); pool.shutdownNow(); }
 }
}
