package com.clinic.booking.exception;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import java.util.Map;
@RestControllerAdvice
public class ApiErrors {
 @ExceptionHandler(BookingConflict.class) public ResponseEntity<?> conflict(BookingConflict e) {
  return ResponseEntity.status(409).body(Map.of("message",e.getMessage())); }
 @ExceptionHandler(InvalidRequest.class) public ResponseEntity<?> invalid(InvalidRequest e) {
  return ResponseEntity.badRequest().body(Map.of("message",e.getMessage())); }
 @ExceptionHandler({MethodArgumentNotValidException.class, org.springframework.http.converter.HttpMessageNotReadableException.class})
 public ResponseEntity<?> validation(Exception e) { return ResponseEntity.badRequest().body(Map.of("message","Please check the supplied fields.")); }
 @ExceptionHandler(NotFound.class) public ResponseEntity<?> missing(NotFound e) {
  return ResponseEntity.status(404).body(Map.of("message",e.getMessage())); }
}
