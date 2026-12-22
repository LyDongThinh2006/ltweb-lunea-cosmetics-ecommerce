package com.lunea.dto;

import com.lunea.util.ParamsUtil;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.Set;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

/**
 * Bộ lọc tìm kiếm và phân trang sản phẩm công khai (P06 - GET /products).
 *
 * <p>Thiết kế dạng {@code class} có getter (thay vì {@code record}) để JSP EL 5.0
 * trên Tomcat 10.1 đọc trực tiếp được {@code ${filter.keyword}}, {@code ${filter.categoryId}}, ...
 *
 * <p>Mọi tham số truy vấn sai định dạng (ví dụ {@code page=abc}, {@code categoryId=-1},
 * {@code sort=hack}, {@code minPrice > maxPrice}) đều được chuẩn hóa an toàn thay vì ném lỗi 500.
 */
@Getter
@EqualsAndHashCode
@ToString
public final class ProductFilterDTO {

    public static final int DEFAULT_PAGE = 1;
    public static final int DEFAULT_PAGE_SIZE = 12;
    public static final int MAX_PAGE_SIZE = 48;
    public static final int MAX_KEYWORD_LENGTH = 120;
    public static final BigDecimal MAX_PRICE = new BigDecimal("9999999999999");

    public static final String SORT_NEWEST = "newest";
    public static final String SORT_PRICE_ASC = "price_asc";
    public static final String SORT_PRICE_DESC = "price_desc";
    public static final String SORT_NAME_ASC = "name_asc";

    public static final Set<String> ALLOWED_SORTS = Set.of(
            SORT_NEWEST,
            SORT_PRICE_ASC,
            SORT_PRICE_DESC,
            SORT_NAME_ASC
    );

    private final String keyword;
    private final Long categoryId;
    private final Long brandId;
    private final Long skinTypeId;
    private final BigDecimal minPrice;
    private final BigDecimal maxPrice;
    private final String sort;
    private final int page;
    private final int pageSize;
    private final boolean priceRangeInvalid;

    public ProductFilterDTO(
            String keyword,
            Long categoryId,
            Long brandId,
            Long skinTypeId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String sort,
            int page,
            int pageSize
    ) {
        this.keyword = normalizeKeyword(keyword);
        this.categoryId = positiveOrNull(categoryId);
        this.brandId = positiveOrNull(brandId);
        this.skinTypeId = positiveOrNull(skinTypeId);
        this.minPrice = normalizePrice(minPrice);
        this.maxPrice = normalizePrice(maxPrice);
        this.sort = normalizeSort(sort);
        this.page = Math.max(DEFAULT_PAGE, page);
        this.pageSize = clampPageSize(pageSize);
        this.priceRangeInvalid = this.minPrice != null
                && this.maxPrice != null
                && this.minPrice.compareTo(this.maxPrice) > 0;
    }

    public static ProductFilterDTO from(HttpServletRequest req) {
        return new ProductFilterDTO(
                ParamsUtil.trimmed(req, "keyword"),
                parsePositiveLong(ParamsUtil.trimmed(req, "categoryId")),
                parsePositiveLong(ParamsUtil.trimmed(req, "brandId")),
                parsePositiveLong(ParamsUtil.trimmed(req, "skinTypeId")),
                parsePrice(ParamsUtil.trimmed(req, "minPrice")),
                parsePrice(ParamsUtil.trimmed(req, "maxPrice")),
                ParamsUtil.trimmed(req, "sort"),
                parsePositiveInt(ParamsUtil.trimmed(req, "page"), DEFAULT_PAGE),
                DEFAULT_PAGE_SIZE
        );
    }

    public int getOffset() {
        long offset = (long) (page - 1) * pageSize;
        return offset > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) offset;
    }

    public boolean isHasActiveFilters() {
        return keyword != null
                || categoryId != null
                || brandId != null
                || skinTypeId != null
                || minPrice != null
                || maxPrice != null;
    }

    public ProductFilterDTO withPage(int targetPage) {
        return new ProductFilterDTO(
                keyword,
                categoryId,
                brandId,
                skinTypeId,
                minPrice,
                maxPrice,
                sort,
                targetPage,
                pageSize
        );
    }

    private static String normalizeKeyword(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        return trimmed.length() > MAX_KEYWORD_LENGTH
                ? trimmed.substring(0, MAX_KEYWORD_LENGTH)
                : trimmed;
    }

    private static Long positiveOrNull(Long value) {
        return value != null && value > 0 ? value : null;
    }

    private static Long parsePositiveLong(String raw) {
        if (raw == null || raw.isEmpty()) {
            return null;
        }
        try {
            long parsed = Long.parseLong(raw);
            return parsed > 0 ? parsed : null;
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static int parsePositiveInt(String raw, int fallback) {
        if (raw == null || raw.isEmpty()) {
            return fallback;
        }
        try {
            int parsed = Integer.parseInt(raw);
            return parsed >= 1 ? parsed : fallback;
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static BigDecimal parsePrice(String raw) {
        if (raw == null || raw.isEmpty()) {
            return null;
        }
        try {
            return normalizePrice(new BigDecimal(raw));
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static BigDecimal normalizePrice(BigDecimal value) {
        if (value == null || value.compareTo(BigDecimal.ZERO) < 0) {
            return null;
        }
        BigDecimal rounded = value.setScale(0, RoundingMode.DOWN);
        if (rounded.compareTo(MAX_PRICE) > 0) {
            return null;
        }
        return rounded;
    }

    private static String normalizeSort(String raw) {
        if (raw == null || raw.isBlank()) {
            return SORT_NEWEST;
        }
        String normalized = raw.trim().toLowerCase(Locale.ROOT);
        return ALLOWED_SORTS.contains(normalized) ? normalized : SORT_NEWEST;
    }

    private static int clampPageSize(int size) {
        if (size < 1) {
            return DEFAULT_PAGE_SIZE;
        }
        return Math.min(size, MAX_PAGE_SIZE);
    }
}
