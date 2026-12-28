<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:url var="statisticsUrl" value="/admin/statistics"/>
<c:url var="csvUrl" value="/admin/statistics">
    <c:param name="export" value="csv"/>
    <c:param name="preset" value="custom"/>
    <c:param name="from" value="${query.from}"/>
    <c:param name="to" value="${query.to}"/>
    <c:param name="groupBy" value="${query.groupBy}"/>
    <c:param name="compare" value="${query.compare}"/>
    <c:param name="sort" value="${query.sort}"/>
    <c:param name="basis" value="${query.basis}"/>
</c:url>
<c:set var="daily" value="${query.basis eq 'daily' and report.grouping ne 'day'}"/>
<c:set var="hasData" value="${report.exportable}"/>
<c:set var="comparisonName" value="${query.compare eq 'year' ? 'cùng kỳ năm trước' : 'kỳ liền trước'}"/>
<t:layout title="Thống kê" admin="true" activeNav="statistics" extraCss="/assets/css/statistics.css" extraJs="/assets/js/statistics.js">
    <section class="ls-page" aria-labelledby="statistics-heading">
        <div class="la-title"><div>
            <span class="la-kicker">BÁN HÀNG</span>
            <h1 id="statistics-heading">Thống kê kinh doanh</h1>
            <p>Phân tích doanh thu, đơn hàng và hiệu quả bán hàng của LUNEA.</p>
        </div></div>

        <form id="statistics-query" action="${statisticsUrl}" method="get" data-statistics-form hidden>
            <input type="hidden" name="preset" value="${query.preset}"/>
            <input type="hidden" name="metric" value="${query.metric}"/>
            <c:if test="${query.preset ne 'custom'}">
                <input type="hidden" name="from" value="<c:out value='${query.from}'/>"/>
                <input type="hidden" name="to" value="<c:out value='${query.to}'/>"/>
            </c:if>
            <c:if test="${report.grouping eq 'day'}"><input type="hidden" name="basis" value="${query.basis}"/></c:if>
        </form>

        <div class="ls-report">
            <section class="la-panel ls-filter" aria-label="Bộ lọc báo cáo">
                <div class="ls-filter-top">
                    <div class="ls-filter-title"><span class="ls-filter-icon"><t:statistics-icon name="calendar" size="19"/></span>
                        <div><h2>Khoảng thời gian</h2><p class="la-muted"><c:out value="${query.range.label}"/></p></div>
                    </div>
                    <div class="ls-export-actions">
                        <c:choose>
                            <c:when test="${hasData}"><a class="la-btn la-outline ls-download" href="<c:out value='${csvUrl}'/>" download data-csv-download><t:statistics-icon name="download" size="16"/> Xuất CSV</a></c:when>
                            <c:otherwise><button type="button" class="la-btn la-outline" disabled><t:statistics-icon name="download" size="16"/> Xuất CSV</button></c:otherwise>
                        </c:choose>
                    </div>
                </div>
                <div class="ls-presets" role="group" aria-label="Khoảng thời gian nhanh">
                    <c:forTokens var="entry" items="7:7 ngày|30:30 ngày|90:90 ngày|month:Tháng này|year:Năm này|lastYear:Năm trước|custom:Tùy chỉnh" delims="|">
                        <c:set var="parts" value="${fn:split(entry, ':')}"/>
                        <button form="statistics-query" type="submit" name="choosePreset" value="${parts[0]}" formnovalidate
                                class="ls-preset ${query.preset eq parts[0] ? 'active' : ''}" aria-pressed="${query.preset eq parts[0]}"><c:out value="${parts[1]}"/></button>
                    </c:forTokens>
                </div>
                <c:if test="${query.preset eq 'custom'}">
                    <div class="ls-date-form" data-date-range>
                        <div class="la-field"><label for="ls-from">Từ ngày</label>
                            <input type="date" form="statistics-query" id="ls-from" name="from" value="<c:out value='${query.from}'/>"
                                   lang="vi-VN" required aria-invalid="${not empty query.error}" aria-describedby="ls-date-error"/>
                            <small class="ls-date-readout" data-date-readout="ls-from"></small>
                        </div>
                        <div class="la-field"><label for="ls-to">Đến ngày</label>
                            <input type="date" form="statistics-query" id="ls-to" name="to" value="<c:out value='${query.to}'/>"
                                   lang="vi-VN" required aria-invalid="${not empty query.error}" aria-describedby="ls-date-error"/>
                            <small class="ls-date-readout" data-date-readout="ls-to"></small>
                        </div>
                        <div class="ls-date-actions">
                            <button form="statistics-query" type="submit" class="la-btn la-primary" data-range-apply>Áp dụng</button>
                            <button type="button" class="la-btn la-outline" data-range-cancel hidden>Hủy thay đổi</button>
                        </div>
                        <p id="ls-date-error" class="la-error ls-filter-error" role="alert" ${empty query.error ? 'hidden' : ''}><c:out value="${query.error}"/></p>
                        <p class="ls-filter-pending" role="status" data-range-pending hidden>Khoảng ngày mới chưa áp dụng. Hãy nhấn Áp dụng trước khi xuất báo cáo.</p>
                    </div>
                </c:if>
                <div class="ls-filter-options">
                    <label class="ls-select"><span>So sánh</span>
                        <select form="statistics-query" name="compare" data-report-option>
                            <option value="none" ${query.compare eq 'none' ? 'selected' : ''}>Không so sánh</option>
                            <option value="previous" ${query.compare eq 'previous' ? 'selected' : ''}>Kỳ liền trước</option>
                            <option value="year" ${query.compare eq 'year' ? 'selected' : ''}>Cùng kỳ năm trước</option>
                        </select>
                    </label>
                    <p class="ls-comparison-note">
                        <c:choose>
                            <c:when test="${query.compare eq 'none'}">Đang tắt so sánh.</c:when>
                            <c:when test="${report.comparable}">So sánh với <c:out value="${previousRange.label}"/><c:if test="${query.range.days ne previousRange.days}"> · Hai kỳ có số ngày khác nhau.</c:if></c:when>
                            <c:when test="${not empty previousRange}">Không đủ dữ liệu cho kỳ <c:out value="${previousRange.label}"/></c:when>
                            <c:otherwise>Không đủ dữ liệu để so sánh.</c:otherwise>
                        </c:choose>
                    </p>
                </div>
                <div class="ls-filter-meta">
                    <span>Ngày chốt dữ liệu: <c:out value="${query.todayLabel}"/> · Khoảng chọn tối đa 366 ngày</span>
                    <span>Dữ liệu đơn hàng LUNEA · Giờ Việt Nam</span>
                </div>
                <c:if test="${not empty query.range and not empty report.range and query.range.end ne report.range.end}">
                    <div class="la-notice warning" role="status"><div><strong>Chỉ có dữ liệu một phần</strong><p>Biểu đồ, chỉ số và tệp xuất chỉ tính đến <c:out value="${query.todayLabel}"/>.</p></div></div>
                </c:if>
                <c:if test="${not hasData and empty query.error}">
                    <div class="la-notice warning" role="status">Không có đơn hàng trong khoảng đã chọn. Xuất báo cáo không khả dụng.</div>
                </c:if>
                <c:if test="${hasData}">
                    <p class="la-notice" role="status" data-csv-status hidden></p>
                    <details class="ls-csv-preview" data-csv-preview>
                        <summary>Xem nội dung CSV</summary>
                        <div class="ls-csv-preview-body">
                            <div class="ls-csv-intro">
                                <p class="la-muted">Dữ liệu đúng theo kỳ đã áp dụng. Có thể sao chép thủ công nếu trình duyệt chặn tải tệp.</p>
                                <button type="button" class="la-btn la-outline" data-csv-copy disabled>Sao chép CSV</button>
                            </div>
                            <textarea aria-label="Nội dung CSV" readonly rows="5"></textarea>
                        </div>
                    </details>
                </c:if>
                <noscript><button form="statistics-query" class="la-btn la-primary" type="submit">Áp dụng</button></noscript>
            </section>

            <div class="ls-metrics">
                <c:forEach var="metric" items="${report.metrics}" varStatus="index">
                    <div class="ls-metric">
                        <div class="ls-metric-top"><span><c:out value="${metric.label}"/></span><span class="ls-metric-icon"><t:statistics-icon name="${metric.icon}" size="20"/></span></div>
                        <strong><t:statistics-value value="${not hasData or (index.index eq 3 and stats.completed eq 0) ? null : metric.value}" kind="${metric.currency ? 'money' : 'number'}"/></strong>
                        <small><c:choose><c:when test="${index.index eq 1 and hasData}">Trong <t:statistics-value value="${stats.orders}"/> đơn hàng</c:when><c:otherwise><c:out value="${metric.hint}"/></c:otherwise></c:choose></small>
                        <div class="ls-change-row">
                            <c:set var="change" value="${report.comparable ? metric.change : null}"/>
                            <c:choose>
                                <c:when test="${not empty change}">
                                    <span class="ls-change ${change gt 0 ? 'up' : change lt 0 ? 'down' : 'flat'}">
                                        <c:if test="${change ne 0}"><t:statistics-icon name="${change gt 0 ? 'up' : 'down'}" size="14"/>${change gt 0 ? '+' : '−'}</c:if><t:statistics-value value="${change lt 0 ? -change : change}" kind="percent"/>
                                    </span><span>so với <c:out value="${comparisonName}"/></span>
                                </c:when>
                                <c:otherwise><span class="ls-change flat">—</span><span>${query.compare eq 'none' ? 'không so sánh' : report.comparable ? 'kỳ so sánh bằng 0' : 'chưa có kỳ so sánh'}</span></c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                </c:forEach>
            </div>

            <%@ include file="statistics-charts.jspf" %>
            <%@ include file="statistics-breakdowns.jspf" %>
            <%@ include file="statistics-tables.jspf" %>
        </div>
    </section>
</t:layout>
