package com.lunea.entity;

import jakarta.persistence.*;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.Hibernate;

@Entity
@Table(name = "suppliers")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SupplierEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 20)
    private String phone;

    @Column(length = 150)
    private String email;

    @Column(length = 500)
    private String address;

    private SupplierEntity(String name, String phone, String email, String address) {
        update(name, phone, email, address);
    }

    public static SupplierEntity create(String name, String phone, String email, String address) {
        return new SupplierEntity(name, phone, email, address);
    }

    public void update(String name, String phone, String email, String address) {
        this.name = Objects.requireNonNull(name, "Tên nhà cung cấp không được để trống").trim();
        this.phone = trimToNull(phone);
        this.email = trimToNull(email);
        this.address = trimToNull(address);
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || Hibernate.getClass(this) != Hibernate.getClass(other)) {
            return false;
        }
        SupplierEntity that = (SupplierEntity) other;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Hibernate.getClass(this).hashCode();
    }
}
