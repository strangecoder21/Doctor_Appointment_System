package com.clinic.booking.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.*;

@Service
public class JwtService {
 private final ObjectMapper json;
 private final byte[] secret;
 private final long tokenSeconds;
 public JwtService(ObjectMapper json, @Value("${clinic.auth.jwt-secret}") String secret,
   @Value("${clinic.auth.token-minutes:30}") long tokenMinutes) {
  this.json=json; this.secret=secret.getBytes(StandardCharsets.UTF_8); this.tokenSeconds=tokenMinutes*60;
  if(this.secret.length<32) throw new IllegalStateException("JWT_SECRET must be at least 32 characters.");
 }
 public long tokenSeconds() { return tokenSeconds; }
 public String issue(String email,String role) {
  long now=Instant.now().getEpochSecond();
  try {
   String header=encode(json.writeValueAsBytes(Map.of("alg","HS256","typ","JWT")));
   String payload=encode(json.writeValueAsBytes(Map.of("sub",email,"role",role,"iat",now,"exp",now+tokenSeconds)));
   String body=header+"."+payload;
   return body+"."+encode(sign(body));
  } catch(Exception e) { throw new IllegalStateException("Unable to issue access token.",e); }
 }
 public Map<String,Object> verify(String token) {
  try {
   String[] pieces=token.split("\\.");
   if(pieces.length!=3) throw new IllegalArgumentException();
   String body=pieces[0]+"."+pieces[1];
   if(!MessageDigest.isEqual(sign(body),Base64.getUrlDecoder().decode(pieces[2]))) throw new IllegalArgumentException();
   Map<String,Object> claims=json.readValue(Base64.getUrlDecoder().decode(pieces[1]),new TypeReference<>(){});
   Number exp=(Number)claims.get("exp");
   if(exp==null || exp.longValue()<=Instant.now().getEpochSecond()) throw new IllegalArgumentException();
   return claims;
  } catch(Exception e) { throw new IllegalArgumentException("Invalid or expired token."); }
 }
 private byte[] sign(String value) throws Exception { Mac mac=Mac.getInstance("HmacSHA256"); mac.init(new SecretKeySpec(secret,"HmacSHA256")); return mac.doFinal(value.getBytes(StandardCharsets.UTF_8)); }
 private String encode(byte[] value) { return Base64.getUrlEncoder().withoutPadding().encodeToString(value); }
}
