package com.lunea.dto;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
public final class StatisticsQuery {
    private static final DateTimeFormatter LABEL = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Map<String, Integer> DAYS = Map.of("7", 7, "30", 30, "90", 90);

    private final LocalDate today;
    private final String preset;
    private final String groupBy;
    private final String compare;
    private final String sort;
    private final String metric;
    private final String basis;
    private final String from;
    private final String to;
    private final String error;
    private final DateRange range;

    public StatisticsQuery(HttpServletRequest request) {
        today = LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"));
        String start = request.getParameter("from");
        String end = request.getParameter("to");
        Set<String> presets = Set.of("7", "30", "90", "month", "year", "lastYear", "custom");
        String currentPreset = option(request, "preset", start == null && end == null ? "30" : "custom", presets);
        preset = option(request, "choosePreset", currentPreset, presets);
        groupBy = option(request, "groupBy", "auto", Set.of("auto", "day", "week", "month"));
        compare = option(request, "compare", "previous", Set.of("none", "previous", "year"));
        sort = option(request, "sort", "sold", Set.of("sold", "revenue"));
        Set<String> metrics = Set.of("revenue", "completed");
        metric = option(request, "chooseMetric", option(request, "metric", "revenue", metrics), metrics);
        basis = option(request, "basis", "total", Set.of("total", "daily"));
        if ("custom".equals(preset)) {
            from = Objects.toString(start, "");
            to = Objects.toString(end, "");
        } else {
            DateRange defaults = presetRange(preset);
            from = defaults.getStart().toString();
            to = defaults.getEnd().toString();
        }

        LocalDate first = parse(from);
        LocalDate last = parse(to);
        if (from.isBlank() || to.isBlank()) {
            error = "Vui lòng chọn đầy đủ ngày bắt đầu và ngày kết thúc.";
        } else if (first == null || last == null) {
            error = "Ngày không hợp lệ.";
        } else if (last.isBefore(first)) {
            error = "Ngày bắt đầu phải không muộn hơn ngày kết thúc.";
        } else if (ChronoUnit.DAYS.between(first, last) >= 366) {
            error = "Chọn khoảng thời gian tối đa 366 ngày để hiển thị báo cáo.";
        } else {
            error = null;
        }
        range = error == null ? new DateRange(first, last) : null;
    }

    public DateRange availableRange() {
        if (range == null || range.getStart().isAfter(today)) return null;
        return new DateRange(range.getStart(), range.getEnd().isAfter(today) ? today : range.getEnd());
    }

    public DateRange comparisonRange() {
        if (range == null || "none".equals(compare) || range.getEnd().isAfter(today)) return null;
        LocalDate start = range.getStart();
        return "year".equals(compare)
                ? new DateRange(start.minusYears(1), range.getEnd().minusYears(1))
                : new DateRange(start.minusDays(range.getDays()), start.minusDays(1));
    }

    public String getTodayLabel() {
        return today.format(LABEL);
    }

    private DateRange presetRange(String key) {
        return switch (key) {
            case "month" -> new DateRange(today.withDayOfMonth(1), today);
            case "year" -> new DateRange(today.withDayOfYear(1), today);
            case "lastYear" -> new DateRange(today.minusYears(1).withDayOfYear(1), today.withDayOfYear(1).minusDays(1));
            default -> new DateRange(today.minusDays(DAYS.get(key) - 1L), today);
        };
    }

    private static String option(HttpServletRequest request, String key, String fallback, Set<String> values) {
        String value = request.getParameter(key);
        return value != null && values.contains(value) ? value : fallback;
    }

    private static LocalDate parse(String value) {
        if (!value.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) return null;
        try {
            LocalDate date = LocalDate.parse(value);
            return date.getYear() >= 2 ? date : null;
        } catch (DateTimeParseException invalid) {
            return null;
        }
    }

    @Getter
    @RequiredArgsConstructor
    public static final class DateRange {
        private final LocalDate start;
        private final LocalDate end;

        public long getDays() {
            return ChronoUnit.DAYS.between(start, end) + 1;
        }

        public String getLabel() {
            return start.format(LABEL) + " – " + end.format(LABEL);
        }
    }
}
