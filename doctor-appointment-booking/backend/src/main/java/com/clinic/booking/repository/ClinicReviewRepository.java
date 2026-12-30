package com.clinic.booking.repository;
import com.clinic.booking.entity.ClinicReview;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ClinicReviewRepository extends JpaRepository<ClinicReview,Long> {
 List<ClinicReview> findTop6ByOrderByCreatedAtDesc();
}
