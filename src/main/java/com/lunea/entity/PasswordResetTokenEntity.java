package com.lunea.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.Hibernate;

import java.time.LocalDateTime;

@Entity
@Table(name = "password_reset_tokens", indexes = {
    @Index(name = "idx_password_reset_tokens_user_created", columnList = "user_id, created_at")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PasswordResetTokenEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @Column(nullable = false, length = 64)
    private String otpHash;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    @Column
    private LocalDateTime usedAt;

    @Column(nullable = false)
    private int failedAttempts = 0;

    @Column(nullable = false)
    private boolean invalidated = false;

    private PasswordResetTokenEntity(UserEntity user, String otpHash, LocalDateTime createdAt, LocalDateTime expiresAt) {
        this.user = user;
        this.otpHash = otpHash;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.failedAttempts = 0;
        this.invalidated = false;
    }

    public static PasswordResetTokenEntity create(
        UserEntity user,
        String otpHash,
        LocalDateTime createdAt,
        LocalDateTime expiresAt
    ) {
        return new PasswordResetTokenEntity(user, otpHash, createdAt, expiresAt);
    }

    public boolean isExpired(LocalDateTime now) {
        return !now.isBefore(expiresAt);
    }

    public boolean isUsable(LocalDateTime now, int maxAttempts) {
        return !invalidated && usedAt == null && failedAttempts < maxAttempts && !isExpired(now);
    }

    public void recordFailedAttempt(int maxAttempts) {
        this.failedAttempts++;
        if (this.failedAttempts >= maxAttempts) {
            this.invalidated = true;
        }
    }

    public void markUsed(LocalDateTime now) {
        this.usedAt = now;
    }

    public void invalidate() {
        this.invalidated = true;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (other == null || Hibernate.getClass(this) != Hibernate.getClass(other)) return false;
        PasswordResetTokenEntity that = (PasswordResetTokenEntity) other;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return Hibernate.getClass(this).hashCode();
    }
}
