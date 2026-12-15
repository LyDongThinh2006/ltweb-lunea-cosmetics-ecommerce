package com.lunea.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.Hibernate;

@Entity
@Table(name = "addresses", indexes = @Index(name = "ix_address_customer", columnList = "customer_id"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AddressEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private CustomerEntity customer;

    @Column(nullable = false, length = 100)
    private String receiverName;

    @Column(nullable = false, length = 20)
    private String receiverPhone;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ward_id", nullable = false)
    private RegionEntity ward;

    @Column(nullable = false, length = 255)
    private String street;

    @Column(nullable = false)
    private boolean isDefault;

    @Column(nullable = false)
    private boolean archived;

    private AddressEntity(CustomerEntity customer, String receiverName, String receiverPhone,
                          RegionEntity ward, String street, boolean isDefault) {
        this.customer = customer;
        this.receiverName = receiverName.trim();
        this.receiverPhone = receiverPhone.trim();
        this.ward = ward;
        this.street = street.trim();
        this.isDefault = isDefault;
        this.archived = false;
    }

    public static AddressEntity create(CustomerEntity customer, String receiverName, String receiverPhone,
                                       RegionEntity ward, String street, boolean isDefault) {
        return new AddressEntity(customer, receiverName, receiverPhone, ward, street, isDefault);
    }

    public void update(String receiverName, String receiverPhone, RegionEntity ward, String street, boolean isDefault) {
        this.receiverName = receiverName.trim();
        this.receiverPhone = receiverPhone.trim();
        this.ward = ward;
        this.street = street.trim();
        this.isDefault = isDefault;
    }

    public void markDefault(boolean isDefault) {
        this.isDefault = isDefault;
    }

    public void archive() {
        this.archived = true;
        this.isDefault = false;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (other == null || Hibernate.getClass(this) != Hibernate.getClass(other)) return false;
        AddressEntity that = (AddressEntity) other;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return Hibernate.getClass(this).hashCode();
    }
}
