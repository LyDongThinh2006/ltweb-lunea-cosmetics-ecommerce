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

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private CustomerEntity(String fullName, String email, String passwordHash, String phone) {
        super(fullName, email, passwordHash, phone);
        this.createdAt = LocalDateTime.now();
    }

    public static CustomerEntity create(String fullName, String email, String passwordHash, String phone) {
        return new CustomerEntity(fullName, email, passwordHash, phone);
    }

    public void updateProfile(String fullName, String phone, LocalDate dateOfBirth, EGender gender) {
        updateContact(fullName, phone);
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
    }
}
