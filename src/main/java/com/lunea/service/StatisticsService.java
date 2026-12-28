package com.lunea.service;

import com.lunea.dao.StatisticsDAO;
import com.lunea.dto.StatisticsQuery;
import com.lunea.dto.StatisticsQuery.DateRange;
import com.lunea.entity.OrderEntity;
import com.lunea.entity.OrderItemEntity;
import com.lunea.entity.PaymentEntity;
import com.lunea.entity.ProductEntity;
import com.lunea.entity.enums.EOrderStatus;
import com.lunea.entity.enums.EPaymentStatus;
import com.lunea.service.StatisticsReport.Period;
import com.lunea.service.StatisticsReport.Row;
import com.lunea.service.StatisticsReport.Summary;
import com.lunea.util.TransactionUtil;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class StatisticsService {
    private static final BigDecimal ZERO = BigDecimal.ZERO;
    private static final Comparator<Row> BY_REVENUE = Comparator.comparing(Row::getRevenue).reversed();
    private static final Comparator<Row> BY_COUNT = Comparator.comparingLong(Row::getCount).reversed();
    private final StatisticsDAO dao = new StatisticsDAO();

    public StatisticsReport load(StatisticsQuery query) {
        DateRange range = query.availableRange();
        if (range == null) {
            return new StatisticsReport(null, new Summary(), new Summary(), List.of(), query.getGroupBy());
        }
        return TransactionUtil.readSnapshot(em -> {
            Summary current = summarize(em, range, query.getSort(), true);
            DateRange previousRange = query.comparisonRange();
            Summary previous = previousRange == null
                    ? new Summary() : summarize(em, previousRange, query.getSort(), false);
            String grouping = grouping(query.getGroupBy(), range.getDays());
            return new StatisticsReport(range, current, previous, periods(range, grouping, current.days), grouping);
        });
    }

    private Summary summarize(EntityManager em, DateRange range, String sort, boolean breakdown) {
        Summary summary = new Summary();
        Set<Long> buyers = new HashSet<>();
        Map<Long, Row> products = new LinkedHashMap<>();
        Map<Long, Row> categories = new LinkedHashMap<>();
        Map<Long, Row> brands = new LinkedHashMap<>();
        Map<String, Row> coupons = new LinkedHashMap<>();
        List<OrderEntity> orders = dao.findOrders(em, range);
        Map<Long, PaymentEntity> payments = breakdown && !orders.isEmpty() ? dao.capturedPayments(em, range) : Map.of();
        for (OrderEntity order : orders) {
            summary.orders++;
            summary.statuses.get(order.getStatus().ordinal()).count++;
            PaymentEntity payment = payments.get(order.getId());
            if (order.getStatus() == EOrderStatus.CANCELED && payment != null
                    && payment.getStatus() == EPaymentStatus.REFUNDED) {
                summary.refundedOrders++;
                summary.refunds = summary.refunds.add(payment.getAmount());
            }
            if (order.getStatus() != EOrderStatus.COMPLETED) continue;

            BigDecimal gross = order.getSubtotal();
            BigDecimal discount = order.getDiscountAmount();
            BigDecimal net = gross.subtract(discount);
            summary.completed++;
            summary.gross = summary.gross.add(gross);
            summary.discounts = summary.discounts.add(discount);
            summary.revenue = summary.revenue.add(net);
            buyers.add(order.getCustomer().getId());
            if (!breakdown) continue;

            summary.days.computeIfAbsent(order.getCreatedAt().toLocalDate(), day -> new Row("", "", ""))
                    .add(1, net, discount);
            if (payment != null && payment.getStatus() == EPaymentStatus.COMPLETED) {
                summary.payments.get(payment.getMethod().ordinal()).add(1, net, discount);
            }
            if (order.getCoupon() != null) {
                String code = order.getCoupon().getCode();
                coupons.computeIfAbsent(code, key -> new Row(key, key, "")).add(1, net, discount);
            }

            BigDecimal grossSoFar = ZERO;
            BigDecimal allocated = ZERO;
            List<OrderItemEntity> items = order.getItems().stream()
                    .sorted(Comparator.comparing(OrderItemEntity::getId)).toList();
            for (OrderItemEntity item : items) {
                BigDecimal lineGross = item.getLineTotal();
                grossSoFar = grossSoFar.add(lineGross);
                BigDecimal discountSoFar = allocateDiscount(discount, grossSoFar, gross);
                BigDecimal lineDiscount = discountSoFar.subtract(allocated);
                allocated = discountSoFar;
                BigDecimal lineNet = lineGross.subtract(lineDiscount);
                ProductEntity product = item.getVariant().getProduct();
                String category = product.getCategory().getName();
                String brand = product.getBrand().getName();
                products.computeIfAbsent(product.getId(), id -> new Row(id.toString(), item.getProductName(),
                                brand + " · " + category))
                        .add(item.getQuantity(), lineNet, lineDiscount);
                categories.computeIfAbsent(product.getCategory().getId(), id -> new Row(id.toString(), category, ""))
                        .add(item.getQuantity(), lineNet, lineDiscount);
                brands.computeIfAbsent(product.getBrand().getId(), id -> new Row(id.toString(), brand, ""))
                        .add(item.getQuantity(), lineNet, lineDiscount);
                summary.units += item.getQuantity();
            }
        }
        summary.customers = buyers.size();
        if (breakdown) {
            summary.newCustomers = buyers.size() - dao.priorPurchasers(em, range.getStart(), buyers).size();
            Comparator<Row> order = "revenue".equals(sort) ? BY_REVENUE.thenComparing(BY_COUNT)
                    : BY_COUNT.thenComparing(BY_REVENUE);
            products.values().stream().sorted(order.thenComparing(Row::getLabel)).forEach(summary.products::add);
            categories.values().stream().sorted(BY_REVENUE.thenComparing(Row::getLabel)).forEach(summary.categories::add);
            brands.values().stream().sorted(BY_REVENUE.thenComparing(Row::getLabel)).forEach(summary.brands::add);
            coupons.values().stream().sorted(BY_COUNT.thenComparing(Row::getLabel)).forEach(summary.coupons::add);
        }
        return summary;
    }

    static BigDecimal allocateDiscount(BigDecimal discount, BigDecimal grossSoFar, BigDecimal gross) {
        if (gross.signum() == 0) return ZERO;
        // Differences between rounded cumulative allocations preserve the exact discount to the cent.
        return discount.multiply(grossSoFar).divide(gross, 2, RoundingMode.HALF_UP);
    }

    private static String grouping(String requested, long days) {
        if (!"auto".equals(requested)) return requested;
        if (days <= 31) return "day";
        return days <= 120 ? "week" : "month";
    }

    private static List<Period> periods(DateRange range, String grouping, Map<LocalDate, Row> sales) {
        List<Period> periods = new ArrayList<>();
        LocalDate start = range.getStart();
        while (!start.isAfter(range.getEnd())) {
            LocalDate naturalStart = switch (grouping) {
                case "week" -> start.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                case "month" -> start.withDayOfMonth(1);
                default -> start;
            };
            LocalDate naturalEnd = switch (grouping) {
                case "week" -> naturalStart.plusDays(6);
                case "month" -> naturalStart.with(TemporalAdjusters.lastDayOfMonth());
                default -> start;
            };
            LocalDate end = naturalEnd.isAfter(range.getEnd()) ? range.getEnd() : naturalEnd;
            BigDecimal revenue = ZERO;
            long completed = 0;
            for (LocalDate day = start; !day.isAfter(end); day = day.plusDays(1)) {
                Row row = sales.get(day);
                if (row != null) {
                    revenue = revenue.add(row.revenue);
                    completed += row.count;
                }
            }
            periods.add(new Period(new DateRange(start, end), !start.equals(naturalStart) || !end.equals(naturalEnd),
                    revenue, completed));
            start = end.plusDays(1);
        }
        return periods;
    }
}
