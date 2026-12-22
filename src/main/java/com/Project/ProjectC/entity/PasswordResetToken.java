package com.Project.ProjectC.entity;
import jakarta.persistence.*;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.Setter;
@Entity @Table(name="password_reset_tokens") @Getter @Setter
public class PasswordResetToken {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="user_id") private User user;
 @Column(nullable=false,unique=true,length=64) private String tokenHash;
 @Column(nullable=false) private OffsetDateTime expiresAt;
 private OffsetDateTime usedAt;
 @Column(nullable=false) private OffsetDateTime createdAt;
}
