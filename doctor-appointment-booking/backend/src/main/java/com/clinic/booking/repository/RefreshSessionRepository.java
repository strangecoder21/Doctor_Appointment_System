package com.clinic.booking.repository;
import com.clinic.booking.entity.RefreshSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface RefreshSessionRepository extends JpaRepository<RefreshSession,Long> {
 Optional<RefreshSession> findByTokenHash(String tokenHash);
}
