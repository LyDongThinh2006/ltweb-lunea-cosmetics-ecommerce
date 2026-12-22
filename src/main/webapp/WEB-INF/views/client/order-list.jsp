<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:url var="homeUrl" value="/home"/>
<c:url var="ordersUrl" value="/account/orders"/>
<t:layout title="Đơn hàng của tôi" extraCss="/assets/css/orders.css">
    <fmt:setLocale value="vi_VN"/>
    <c:set var="activeTab" value="orders"/>
    <div class="lu-account-shell">
        <%@ include file="/WEB-INF/views/fragments/account-sidebar.jspf" %>
        <section class="orders-page account-orders" aria-labelledby="orders-title">
            <nav class="orders-breadcrumb" aria-label="Điều hướng">
                <a href="${fn:escapeXml(homeUrl)}">Trang chủ</a>
                <span aria-hidden="true">/</span>
                <span aria-current="page">Đơn hàng của tôi</span>
            </nav>
            <h1 id="orders-title">Đơn hàng của tôi</h1>
            <c:choose>
                <c:when test="${empty orders}">
                    <div class="order-panel orders-empty">
                        <c:choose>
                            <c:when test="${pageNumber gt 1}">
                                <p>Không có đơn hàng ở trang này.</p>
                                <a class="btn btn-outline" href="${ordersUrl}">Về trang đầu</a>
                            </c:when>
                            <c:otherwise>
                                <p>Bạn chưa có đơn hàng.</p>
                                <a class="btn btn-primary" href="${fn:escapeXml(homeUrl)}">Tiếp tục mua sắm</a>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </c:when>
                <c:otherwise>
                    <ul class="orders-stack orders-list">
                        <c:forEach items="${orders}" var="order">
                            <c:url var="detailUrl" value="/account/orders/detail">
                                <c:param name="id" value="${order.id}"/>
                                <c:if test="${pageNumber gt 1}"><c:param name="page" value="${pageNumber}"/></c:if>
                            </c:url>
                            <li class="order-panel">
                                <div class="order-card-head">
                                    <div>
                                        <h2><c:out value="${order.orderCode}"/></h2>
                                        <time class="orders-muted" datetime="${fn:escapeXml(order.createdAt)}"><c:out
                                            value="${order.createdAtLabel}"/></time>
                                    </div>
                                    <span class="order-badge status-${order.status}"><c:out value="${order.statusLabel}"/></span>
                                </div>
                                <div class="order-card-foot">
                                    <div>
                                        <span class="orders-muted">${order.quantity} sản phẩm</span>
                                        <strong class="order-total"><fmt:formatNumber value="${order.finalTotal}"/> ₫</strong>
                                    </div>
                                    <a class="btn btn-ghost" href="${fn:escapeXml(detailUrl)}"
                                       aria-label="Xem đơn ${fn:escapeXml(order.orderCode)}">Xem chi tiết</a>
                                </div>
                            </li>
                        </c:forEach>
                    </ul>
                    <c:if test="${pageNumber gt 1 or hasNext}">
                        <nav class="pagination orders-pagination" aria-label="Phân trang đơn hàng">
                            <c:if test="${pageNumber gt 1}">
                                <c:url var="previousUrl" value="/account/orders">
                                    <c:param name="page" value="${pageNumber - 1}"/>
                                </c:url>
                                <a class="btn btn-outline" href="${fn:escapeXml(previousUrl)}">Trang trước</a>
                            </c:if>
                            <span aria-current="page">Trang <c:out value="${pageNumber}"/></span>
                            <c:if test="${hasNext}">
                                <c:url var="nextUrl" value="/account/orders">
                                    <c:param name="page" value="${pageNumber + 1}"/>
                                </c:url>
                                <a class="btn btn-outline" href="${fn:escapeXml(nextUrl)}">Trang sau</a>
                            </c:if>
                        </nav>
                    </c:if>
                </c:otherwise>
            </c:choose>
        </section>
    </div>
</t:layout>
