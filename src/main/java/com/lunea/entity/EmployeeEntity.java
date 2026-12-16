package com.lunea.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name="employees")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EmployeeEntity extends UserEntity{

    @Column(nullable = false)
    private LocalDate hireDate;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "role_id", nullable = false)
    private RoleEntity role;

    private EmployeeEntity(String fullName, String email, String passwordHash, String phone, LocalDate hireDate, RoleEntity role) {
        super(fullName, email, passwordHash, phone);
        this.hireDate = hireDate;
        this.role = role;
    }

    public static EmployeeEntity create(String fullName, String email, String passwordHash, String phone, LocalDate hireDate, RoleEntity role) {
        return new EmployeeEntity(fullName, email, passwordHash, phone, hireDate, role);
    }

    public void updateInfo(String fullName, String phone, LocalDate hireDate, RoleEntity role) {
        updateContact(fullName, phone);
        this.hireDate = hireDate;
        this.role = role;
    }
}
