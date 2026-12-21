package com.lunea.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.lunea.dto.ReviewFormDTO;
import com.lunea.entity.BrandEntity;
import com.lunea.entity.CategoryEntity;
import com.lunea.entity.CustomerEntity;
import com.lunea.entity.ProductEntity;
import com.lunea.entity.ReviewEntity;
import com.lunea.entity.enums.EProductStatus;
import com.lunea.exception.BusinessException;
import com.lunea.exception.ValidationException;
import com.lunea.util.ValidationUtil;
import org.junit.jupiter.api.Test;

class ReviewRulesTest {

    @Test
    void rejectsRatingOutside1To5AndOversizedComment() {
        assertThrows(ValidationException.class,
            () -> ValidationUtil.check(new ReviewFormDTO(1L, 0, "Tốt")));
        assertThrows(ValidationException.class,
            () -> ValidationUtil.check(new ReviewFormDTO(1L, 6, "Tốt")));
        assertThrows(ValidationException.class,
            () -> ValidationUtil.check(new ReviewFormDTO(1L, null, "Tốt")));
        assertThrows(ValidationException.class,
            () -> ValidationUtil.check(new ReviewFormDTO(1L, 5, "a".repeat(2001))));
        assertDoesNotThrow(
            () -> ValidationUtil.check(new ReviewFormDTO(1L, 5, "Sản phẩm dịu nhẹ, thấm nhanh")));
    }

    @Test
    void enforcesVerifiedCompletedPurchaseAndSingleReviewPerProduct() {
        assertThrows(BusinessException.class,
            () -> ReviewService.ensureCanCreateReview(false, false));
        assertThrows(BusinessException.class,
            () -> ReviewService.ensureCanCreateReview(true, true));
        assertDoesNotThrow(
            () -> ReviewService.ensureCanCreateReview(true, false));
    }

    @Test
    void reviewEntityTogglesHiddenAndValidatesRating() {
        CustomerEntity customer = CustomerEntity.create("Nguyen An", "an@lunea.vn", "hash", "0901234567");
        BrandEntity brand = new BrandEntity("Lunea", "Việt Nam", null, "");
        CategoryEntity category = new CategoryEntity("Serum", "serum", "", null);
        ProductEntity product = new ProductEntity(
            "Serum dưỡng ẩm", "serum-duong-am", brand, category, "", "", "", EProductStatus.ACTIVE);

        assertThrows(IllegalArgumentException.class,
            () -> ReviewEntity.create(customer, product, 0, "Không hợp lệ"));

        ReviewEntity review = ReviewEntity.create(customer, product, 5, "  Rất dịu nhẹ  ");
        assertFalse(review.isHidden());
        review.hide();
        assertTrue(review.isHidden());
        review.show();
        assertFalse(review.isHidden());
    }
}
