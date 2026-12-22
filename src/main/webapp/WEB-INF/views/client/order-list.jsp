<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:url var="homeUrl" value="/home"/>
<t:layout title="Đơn hàng của tôi" extraCss="/assets/css/orders.css">
    <fmt:setLocale value="vi_VN"/>
    <section class="container orders-page" aria-labelledby="orders-title">
        <nav class="orders-breadcrumb" aria-label="Điều hướng">
            <a href="${fn:escapeXml(homeUrl)}">Trang chủ</a>
            <span aria-hidden="true">/</span>
            <span aria-current="page">Đơn hàng của tôi</span>
        </nav>
        <h1 id="orders-title">Đơn hàng của tôi</h1>
        <c:choose>
            <c:when test="${empty orders}">
                <div class="order-panel orders-empty">
                    <p>Bạn chưa có đơn hàng.</p>
                    <a class="btn btn-primary" href="${fn:escapeXml(homeUrl)}">Tiếp tục mua sắm</a>
                </div>
            </c:when>
            <c:otherwise>
                <ul class="orders-stack orders-list">
                    <c:forEach items="${orders}" var="order">
                        <c:url var="detailUrl" value="/account/orders/detail">
                            <c:param name="id" value="${order.id}"/>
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
            </c:otherwise>
        </c:choose>
    </section>
</t:layout>
