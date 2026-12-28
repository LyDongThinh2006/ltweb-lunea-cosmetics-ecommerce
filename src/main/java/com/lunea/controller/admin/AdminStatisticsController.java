package com.lunea.controller.admin;

import com.lunea.controller.BaseController;
import com.lunea.dto.StatisticsQuery;
import com.lunea.service.StatisticsReport;
import com.lunea.service.StatisticsReport.Row;
import com.lunea.service.StatisticsReport.Summary;
import com.lunea.service.StatisticsService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;

@WebServlet("/admin/statistics")
public final class AdminStatisticsController extends BaseController {
    private final StatisticsService statistics = new StatisticsService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        requireEmployeeRole(request, "ADMIN", "SALES");
        StatisticsQuery query = new StatisticsQuery(request);
        StatisticsReport report = statistics.load(query);
        if ("csv".equals(request.getParameter("export"))) {
            if (!report.isExportable()) {
                response.sendError(422);
                return;
            }
            download(response, query, report);
            return;
        }
        if (query.getError() != null) response.setStatus(422);
        request.setAttribute("query", query);
        request.setAttribute("report", report);
        request.setAttribute("stats", report.getSummary());
        request.setAttribute("previousRange", query.comparisonRange());
        render(request, response, "admin/statistics");
    }

    private static void download(HttpServletResponse response, StatisticsQuery query, StatisticsReport report)
            throws IOException {
        response.setContentType("text/csv");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setHeader("Content-Disposition", "attachment; filename=\"lunea-thong-ke-"
                + query.getFrom() + "_" + query.getTo() + ".csv\"");
        response.setHeader("X-Content-Type-Options", "nosniff");

        PrintWriter out = response.getWriter();
        out.print('\uFEFF');
        Summary summary = report.getSummary();
        row(out, "Khoảng thời gian", query.getRange().getLabel());
        row(out, "Kỳ thực tế", report.getRange().getLabel());
        row(out, "Múi giờ", "Asia/Ho_Chi_Minh");
        row(out, "Quy ước", "Theo ngày đặt đơn; doanh thu đơn hoàn tất sau coupon, không gồm phí giao hàng.");
        row(out, "Chỉ số", "Kỳ hiện tại", "Kỳ so sánh");
        report.getMetrics().forEach(metric -> row(out, metric.getLabel(), metric.getValue(),
                report.isComparable() ? metric.getPrevious() : ""));
        row(out, "Tổng đơn", summary.getOrders());
        row(out, "Doanh thu gộp", summary.getGross());
        row(out, "Giảm giá", summary.getDiscounts());
        row(out, "Tiền hoàn toàn phần của đơn hủy", summary.getRefunds());
        row(out, "Đơn hủy đã hoàn tiền", summary.getRefundedOrders());
        row(out, "Khách mới", summary.getNewCustomers());
        row(out, "Khách quay lại", summary.getReturningCustomers());
        row(out, "Đơn áp dụng coupon", summary.getCouponOrders());
        row(out, "Doanh thu đơn có coupon", summary.getCouponRevenue());
        row(out);
        row(out, "Xu hướng", "Số ngày", "Đơn hoàn thành", "Doanh thu thuần", "Đơn/ngày", "Doanh thu/ngày");
        report.getPeriods().forEach(period -> row(out, period.getRange().getLabel(), period.getRange().getDays(),
                period.getCompleted(), period.getRevenue(), period.getDailyCompleted(), period.getDailyRevenue()));
        row(out);
        row(out, "Trạng thái", "Số đơn");
        summary.getStatuses().forEach(status -> row(out, status.getLabel(), status.getCount()));
        rows(out, "Phương thức thanh toán", "Đơn hoàn thành", summary.getPayments());
        rows(out, "Danh mục", "SL bán ròng", summary.getCategories());
        rows(out, "Thương hiệu", "SL bán ròng", summary.getBrands());
        rows(out, "Sản phẩm", "SL bán ròng", summary.getProducts());
        rows(out, "Coupon", "Đơn hoàn thành", summary.getCoupons());
    }

    private static void rows(PrintWriter out, String heading, String unit, List<Row> rows) {
        row(out);
        row(out, heading, "Chi tiết", unit, "Doanh thu thuần", "Giảm giá");
        rows.forEach(item -> row(out, item.getLabel(), item.getDetail(), item.getCount(),
                item.getRevenue(), item.getDiscount()));
    }

    private static void row(PrintWriter out, Object... values) {
        for (int index = 0; index < values.length; index++) {
            if (index > 0) out.print(',');
            Object value = values[index];
            if (value instanceof Number) {
                out.print(value instanceof BigDecimal money ? money.toPlainString() : value.toString());
            } else {
                String cell = value.toString();
                String trimmed = cell.stripLeading();
                if ((!trimmed.isEmpty() && "=+-@".indexOf(trimmed.charAt(0)) >= 0)
                        || cell.startsWith("\t") || cell.startsWith("\r") || cell.startsWith("\n")) {
                    cell = "'" + cell;
                }
                out.print('"');
                out.print(cell.replace("\"", "\"\""));
                out.print('"');
            }
        }
        out.print("\r\n");
    }
}
