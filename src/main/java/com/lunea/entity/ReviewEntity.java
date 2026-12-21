package com.lunea.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.Hibernate;
import org.hibernate.annotations.Check;

@Entity
@Table(
    name = "reviews",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_review_customer_product",
        columnNames = {"customer_id", "product_id"}
    ),
    indexes = {
        @Index(name = "ix_review_product", columnList = "product_id"),
        @Index(name = "ix_review_customer", columnList = "customer_id")
    }
)
@Check(constraints = "rating between 1 and 5")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ReviewEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private CustomerEntity customer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private ProductEntity product;

    @Column(nullable = false)
    private int rating;

    @Column(length = 2000)
    private String comment;

    @Column(name = "is_hidden", nullable = false)
    private boolean isHidden = false;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    private ReviewEntity(CustomerEntity customer, ProductEntity product, int rating, String comment) {
        this.customer = Objects.requireNonNull(customer, "Khách hàng không được để trống");
        this.product = Objects.requireNonNull(product, "Sản phẩm không được để trống");
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Điểm đánh giá phải từ 1 đến 5");
        }
        this.rating = rating;
        String trimmed = comment == null ? "" : comment.trim();
        this.comment = trimmed.isEmpty() ? null : trimmed;
        this.isHidden = false;
        this.createdAt = LocalDateTime.now();
    }

    public static ReviewEntity create(CustomerEntity customer, ProductEntity product, int rating, String comment) {
        return new ReviewEntity(customer, product, rating, comment);
    }

    public void hide() {
        this.isHidden = true;
    }

    public void show() {
        this.isHidden = false;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || Hibernate.getClass(this) != Hibernate.getClass(other)) {
            return false;
        }
        ReviewEntity that = (ReviewEntity) other;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Hibernate.getClass(this).hashCode();
    }
}
