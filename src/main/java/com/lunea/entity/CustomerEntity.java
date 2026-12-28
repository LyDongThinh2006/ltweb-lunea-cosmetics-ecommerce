package com.lunea.entity;

import com.lunea.entity.enums.EGender;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name="customers")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CustomerEntity extends UserEntity{
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private EGender gender;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "skin_type_id")
    private SkinTypeEntity skinType;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private CustomerEntity(String fullName, String email, String passwordHash, String phone, LocalDateTime createdAt) {
        super(fullName, email, passwordHash, phone);
        this.createdAt = java.util.Objects.requireNonNull(createdAt, "Thiếu thời điểm tạo tài khoản");
    }

    public static CustomerEntity create(String fullName, String email, String passwordHash, String phone) {
        return create(fullName, email, passwordHash, phone, LocalDateTime.now());
    }

    public static CustomerEntity create(String fullName, String email, String passwordHash, String phone,
                                        LocalDateTime createdAt) {
        return new CustomerEntity(fullName, email, passwordHash, phone, createdAt);
    }

    public void updateProfile(String fullName, String phone, LocalDate dateOfBirth, EGender gender, SkinTypeEntity skinType) {
        updateContact(fullName, phone);
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.skinType = skinType;
    }
}
