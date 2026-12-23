package com.lunea.entity;

import com.lunea.entity.enums.EUserStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.Hibernate;

import java.util.Locale;

@Entity
@Table(name="users")
@Inheritance(strategy = InheritanceType.JOINED)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false, length = 100)
    private String passwordHash;

    @Column(nullable = false, length = 20)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EUserStatus status = EUserStatus.ACTIVE;

    protected UserEntity(String fullName, String email, String passwordHash, String phone) {
        this.fullName = fullName == null ? "" : fullName.trim();
        this.email = normalizeEmail(email);
        this.passwordHash = passwordHash;
        this.phone = phone == null ? "" : phone.trim();
        this.status = EUserStatus.ACTIVE;
    }

    public static String normalizeEmail(String rawEmail) {
        return rawEmail == null ? "" : rawEmail.trim().toLowerCase(Locale.ROOT);
    }

    public boolean isActive() {
        return status == EUserStatus.ACTIVE;
    }

    public void lock() {
        this.status = EUserStatus.LOCKED;
    }

    public void unlock() {
        this.status = EUserStatus.ACTIVE;
    }

    public void changePasswordHash(String newPasswordHash) {
        this.passwordHash = newPasswordHash;
    }

    protected void updateContact(String fullName, String phone) {
        this.fullName = fullName.trim();
        this.phone = phone.trim();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (other == null || Hibernate.getClass(this) != Hibernate.getClass(other)) return false;
        UserEntity that = (UserEntity) other;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return Hibernate.getClass(this).hashCode();
    }
}

