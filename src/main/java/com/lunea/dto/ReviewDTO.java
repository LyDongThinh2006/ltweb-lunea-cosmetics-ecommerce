package com.lunea.dto;

import com.lunea.entity.CustomerEntity;
import com.lunea.entity.ProductEntity;
import com.lunea.entity.ReviewEntity;
import java.time.format.DateTimeFormatter;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class ReviewDTO {
    private static final DateTimeFormatter DISPLAY_DATETIME =
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final Long id;
    private final Long productId;
    private final String productName;
    private final String productSlug;
    private final Long customerId;
    private final String customerName;
    private final String customerEmail;
    private final int rating;
    private final String comment;
    private final boolean hidden;
    private final String createdAtText;

    public static ReviewDTO from(ReviewEntity review) {
        ProductEntity product = review.getProduct();
        CustomerEntity customer = review.getCustomer();
        String createdAt = review.getCreatedAt() == null
            ? "" : review.getCreatedAt().format(DISPLAY_DATETIME);
        return new ReviewDTO(
            review.getId(),
            product.getId(),
            product.getName(),
            product.getSlug(),
            customer.getId(),
            customer.getFullName(),
            customer.getEmail(),
            review.getRating(),
            review.getComment() == null ? "" : review.getComment(),
            review.isHidden(),
            createdAt
        );
    }
}
