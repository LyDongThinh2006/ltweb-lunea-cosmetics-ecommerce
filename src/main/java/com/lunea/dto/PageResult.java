package com.lunea.dto;

import java.util.Collections;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

/**
 * Kết quả phân trang dùng chung cho các danh sách hiển thị trên JSP.
 *
 * <p>Sử dụng {@code class} có getter chuẩn JavaBean để JSP EL 5.0 đọc được:
 * {@code ${page.items}}, {@code ${page.page}}, {@code ${page.totalPages}},
 * {@code ${page.hasPrevious}}, {@code ${page.hasNext}}, {@code ${empty page.items}}.
 *
 * @param <T> kiểu DTO của từng phần tử trong trang
 */
@Getter
@EqualsAndHashCode
@ToString
public final class PageResult<T> {

    private final List<T> items;
    private final int page;
    private final int size;
    private final long totalItems;
    private final int totalPages;

    public PageResult(List<T> items, int page, int size, long totalItems) {
        this.items = items == null ? List.of() : Collections.unmodifiableList(List.copyOf(items));
        this.size = Math.max(1, size);
        this.totalItems = Math.max(0L, totalItems);
        this.totalPages = this.totalItems == 0L
                ? 0
                : (int) ((this.totalItems + this.size - 1L) / this.size);
        this.page = Math.max(1, page);
    }

    public static <T> PageResult<T> of(List<T> items, int page, int size, long totalItems) {
        return new PageResult<>(items, page, size, totalItems);
    }

    public static <T> PageResult<T> empty(int page, int size) {
        return new PageResult<>(List.of(), page, size, 0L);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public boolean isHasPrevious() {
        return totalPages > 0 && page > 1;
    }

    public boolean isHasNext() {
        return totalPages > 0 && page < totalPages;
    }

    public int getPreviousPage() {
        return isHasPrevious() ? page - 1 : 1;
    }

    public int getNextPage() {
        return isHasNext() ? page + 1 : Math.max(1, totalPages);
    }

    /**
     * Số thứ tự bản ghi đầu tiên của trang hiện tại (1-based), dùng cho dòng "Hiển thị X–Y trong Z".
     */
    public long getStartItem() {
        if (items.isEmpty()) {
            return 0L;
        }
        return (long) (page - 1) * size + 1L;
    }

    /**
     * Số thứ tự bản ghi cuối cùng của trang hiện tại (1-based).
     */
    public long getEndItem() {
        if (items.isEmpty()) {
            return 0L;
        }
        return getStartItem() + items.size() - 1L;
    }
}
