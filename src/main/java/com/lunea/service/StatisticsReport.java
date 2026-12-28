package com.lunea.service;

import com.lunea.dto.StatisticsQuery.DateRange;
import com.lunea.entity.enums.EOrderStatus;
import com.lunea.entity.enums.EPaymentMethod;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
public final class StatisticsReport {
    private final DateRange range;
    private final Summary summary;
    private final Summary comparison;
    private final List<Period> periods;
    private final String grouping;
    private final List<Metric> metrics;

    StatisticsReport(DateRange range, Summary summary, Summary comparison, List<Period> periods, String grouping) {
        this.range = range;
        this.summary = summary;
        this.comparison = comparison;
        this.periods = periods;
        this.grouping = grouping;
        metrics = List.of(
                new Metric("Doanh thu thuần", summary.revenue, comparison.revenue, true, "wallet",
                        "Sau giảm giá · chưa gồm phí ship"),
                new Metric("Đơn hoàn thành", BigDecimal.valueOf(summary.completed),
                        BigDecimal.valueOf(comparison.completed), false, "package",
                        "Chưa có dữ liệu đơn hàng"),
                new Metric("Khách mua hàng", BigDecimal.valueOf(summary.customers),
                        BigDecimal.valueOf(comparison.customers), false, "users",
                        "Khách có ít nhất 1 đơn hoàn thành"),
                new Metric("Giá trị đơn trung bình", summary.getAverageOrder(), comparison.getAverageOrder(),
                        true, "receipt", "Doanh thu thuần / đơn hoàn thành"));
    }

    public boolean isExportable() {
        return summary.orders > 0;
    }

    public boolean isComparable() {
        return isExportable() && comparison.orders > 0;
    }

    public boolean isPartialBuckets() {
        return periods.stream().anyMatch(Period::isPartial);
    }

    static BigDecimal divide(BigDecimal amount, long count, int scale) {
        return count == 0 ? BigDecimal.ZERO : amount.divide(BigDecimal.valueOf(count), scale, RoundingMode.HALF_UP);
    }

    @Getter
    public static final class Summary {
        long orders;
        long completed;
        long customers;
        long newCustomers;
        long units;
        long refundedOrders;
        BigDecimal revenue = BigDecimal.ZERO;
        BigDecimal gross = BigDecimal.ZERO;
        BigDecimal discounts = BigDecimal.ZERO;
        BigDecimal refunds = BigDecimal.ZERO;
        final Map<LocalDate, Row> days = new LinkedHashMap<>();
        final List<Row> statuses = new ArrayList<>();
        final List<Row> payments = new ArrayList<>();
        final List<Row> products = new ArrayList<>();
        final List<Row> categories = new ArrayList<>();
        final List<Row> brands = new ArrayList<>();
        final List<Row> coupons = new ArrayList<>();

        Summary() {
            for (EOrderStatus status : EOrderStatus.values()) {
                String label = switch (status) {
                    case PACKING -> "Đang đóng gói";
                    case COMPLETED -> "Hoàn tất";
                    default -> status.getLabel();
                };
                statuses.add(new Row(status.name(), label, ""));
            }
            for (EPaymentMethod method : EPaymentMethod.values()) {
                String label = method == EPaymentMethod.COD ? "Thanh toán khi nhận hàng (COD)" : "Chuyển khoản";
                payments.add(new Row(method.name(), label, ""));
            }
        }

        public BigDecimal getAverageOrder() {
            return divide(revenue, completed, 2);
        }

        public long getReturningCustomers() {
            return customers - newCustomers;
        }

        public long getCanceled() {
            return statuses.get(EOrderStatus.CANCELED.ordinal()).getCount();
        }

        public long getCouponOrders() {
            return coupons.stream().mapToLong(Row::getCount).sum();
        }

        public BigDecimal getCouponRevenue() {
            return coupons.stream().map(Row::getRevenue).reduce(BigDecimal.ZERO, BigDecimal::add);
        }
    }

    @Getter
    @RequiredArgsConstructor
    public static final class Row {
        private final String key;
        private final String label;
        private final String detail;
        long count;
        BigDecimal revenue = BigDecimal.ZERO;
        BigDecimal discount = BigDecimal.ZERO;

        void add(long quantity, BigDecimal net, BigDecimal reduction) {
            count += quantity;
            revenue = revenue.add(net);
            discount = discount.add(reduction);
        }
    }

    @Getter
    @RequiredArgsConstructor
    public static final class Metric {
        private final String label;
        private final BigDecimal value;
        private final BigDecimal previous;
        private final boolean currency;
        private final String icon;
        private final String hint;

        public BigDecimal getChange() {
            return previous.signum() == 0 ? null : value.subtract(previous)
                    .multiply(BigDecimal.valueOf(100)).divide(previous, 1, RoundingMode.HALF_UP);
        }
    }

    @Getter
    @RequiredArgsConstructor
    public static final class Period {
        private static final DateTimeFormatter SHORT = DateTimeFormatter.ofPattern("dd/MM");
        private final DateRange range;
        private final boolean partial;
        private final BigDecimal revenue;
        private final long completed;

        public String getLabel() {
            return range.getStart().format(SHORT);
        }

        public BigDecimal getDailyRevenue() {
            return divide(revenue, range.getDays(), 2);
        }

        public BigDecimal getDailyCompleted() {
            return divide(BigDecimal.valueOf(completed), range.getDays(), 2);
        }
    }
}
