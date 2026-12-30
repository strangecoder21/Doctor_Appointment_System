package com.clinic.booking.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import org.hibernate.annotations.JdbcTypeCode;
import java.sql.Types;
@Entity @Table(name="refresh_session")
public class RefreshSession {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false) @JoinColumn(name="user_id") public AppUser user;
 @JdbcTypeCode(Types.CHAR)
 @Column(name="token_hash",nullable=false,unique=true,length=64) public String tokenHash;
 @Column(name="expires_at",nullable=false) public LocalDateTime expiresAt;
 @Column(name="created_at",nullable=false) public LocalDateTime createdAt;
}
