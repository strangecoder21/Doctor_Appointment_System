package com.clinic.booking.controller;

import com.clinic.booking.repository.ClinicReviewRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping("/api/reviews")
public class ReviewController {
 public record ReviewView(Long id,String patientName,int rating,String comment) {}
 private final ClinicReviewRepository reviews;
 public ReviewController(ClinicReviewRepository reviews) { this.reviews=reviews; }
 @GetMapping public List<ReviewView> list() { return reviews.findTop6ByOrderByCreatedAtDesc().stream().map(r->new ReviewView(r.id,r.patientName,r.rating,r.comment)).toList(); }
}
