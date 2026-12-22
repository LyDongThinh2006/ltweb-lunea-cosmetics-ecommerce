<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:url var="ordersUrl" value="/admin/orders"/>
<t:layout title="Quản lý đơn hàng" admin="true" activeNav="orders" extraCss="/assets/css/orders.css">
    <fmt:setLocale value="vi_VN"/>
    <section class="orders-page admin-orders" aria-labelledby="admin-orders-title">
        <div class="page-toolbar">
            <h1 id="admin-orders-title">Quản lý đơn hàng</h1>
            <form method="get" action="${ordersUrl}" class="order-admin-filter">
                <label class="form-label" for="order-status">Trạng thái</label>
                <select class="form-select" id="order-status" name="status">
                    <option value="">Tất cả trạng thái</option>
                    <c:forEach items="${statuses}" var="status">
                        <option value="${status}" ${status eq selectedStatus ? 'selected' : ''}>
                            <c:out value="${status.label}"/>
                        </option>
                    </c:forEach>
                </select>
                <button class="btn btn-outline" type="submit">Lọc</button>
            </form>
        </div>

        <c:choose>
            <c:when test="${empty orders}">
                <p class="order-panel">Không có đơn hàng phù hợp.</p>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="data-table admin-order-table responsive-data-table" aria-labelledby="admin-orders-title">
                        <thead>
                            <tr>
                                <th scope="col">Mã đơn</th>
                                <th scope="col">Khách hàng</th>
                                <th scope="col">Ngày đặt</th>
                                <th scope="col">Đơn hàng</th>
                                <th scope="col">Thanh toán gần nhất</th>
                                <th scope="col">Phải thu</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach items="${orders}" var="row">
                                <c:set var="order" value="${row.summary}"/>
                                <c:url var="detailUrl" value="/admin/orders/detail">
                                    <c:param name="id" value="${order.id}"/>
                                </c:url>
                                <tr>
                                    <td data-label="Mã đơn"><a class="order-admin-link" href="${detailUrl}">
                                        <c:out value="${order.orderCode}"/>
                                    </a></td>
                                    <td data-label="Khách hàng"><c:out value="${row.customerName}"/></td>
                                    <td data-label="Ngày đặt"><c:out value="${order.createdAtLabel}"/></td>
                                    <td data-label="Đơn hàng">
                                        <span class="order-badge status-${order.status}"><c:out
                                                value="${order.statusLabel}"/></span>
                                    </td>
                                    <td data-label="Thanh toán gần nhất">
                                        <c:choose>
                                            <c:when test="${empty row.latestPaymentStatus}">Chưa có thanh toán</c:when>
                                            <c:otherwise>
                                                <span class="order-badge status-${row.latestPaymentStatus}"><c:out
                                                        value="${row.latestPaymentStatus.label}"/></span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td data-label="Phải thu"><fmt:formatNumber value="${order.finalTotal}"/> ₫</td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>

        <c:if test="${pageNumber > 1 or hasNext}">
            <nav class="pagination order-admin-pagination" aria-label="Phân trang đơn hàng">
                <c:if test="${pageNumber > 1}">
                    <c:url var="previousUrl" value="/admin/orders">
                        <c:param name="status" value="${selectedStatus}"/>
                        <c:param name="page" value="${pageNumber - 1}"/>
                    </c:url>
                    <a class="btn btn-outline" rel="prev" href="<c:out value='${previousUrl}'/>">Trang trước</a>
                </c:if>
                <span aria-current="page">Trang <c:out value="${pageNumber}"/></span>
                <c:if test="${hasNext}">
                    <c:url var="nextUrl" value="/admin/orders">
                        <c:param name="status" value="${selectedStatus}"/>
                        <c:param name="page" value="${pageNumber + 1}"/>
                    </c:url>
                    <a class="btn btn-outline" rel="next" href="<c:out value='${nextUrl}'/>">Trang sau</a>
                </c:if>
            </nav>
        </c:if>
    </section>
</t:layout>
