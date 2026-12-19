<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:url var="homeUrl" value="/home"/>
<c:url var="cartCss" value="/assets/css/cart.css"/>
<c:url var="updateUrl" value="/cart/update"/>
<c:url var="removeUrl" value="/cart/remove"/>
<c:url var="checkoutUrl" value="/account/checkout"/>
<c:url var="loginUrl" value="/auth/login">
    <c:param name="returnUrl" value="/account/checkout"/>
</c:url>
<t:layout title="Giỏ hàng">
    <link rel="stylesheet" href="${fn:escapeXml(cartCss)}">
    <fmt:setLocale value="vi_VN"/>
    <section class="container cart-page" aria-labelledby="cart-title">
        <nav class="cart-breadcrumb" aria-label="Điều hướng">
            <a href="${fn:escapeXml(homeUrl)}">Trang chủ</a>
            <span aria-hidden="true">/</span>
            <span aria-current="page">Giỏ hàng</span>
        </nav>
        <h1 id="cart-title">Giỏ hàng của bạn</h1>

        <c:if test="${not empty errors.variantId}">
            <p class="cart-error" role="alert"><c:out value="${errors.variantId}"/></p>
        </c:if>
        <c:if test="${empty editedVariantId and not empty errors.quantity}">
            <p class="cart-error" role="alert"><c:out value="${errors.quantity}"/></p>
        </c:if>

        <c:choose>
            <c:when test="${empty cart.lines}">
                <div class="cart-panel cart-empty">
                    <h2>Giỏ hàng đang trống</h2>
                    <a class="cart-button" href="${fn:escapeXml(homeUrl)}">Về trang chủ</a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="cart-columns">
                    <div class="cart-panel">
                        <h2>Sản phẩm đã chọn</h2>
                        <div class="cart-row cart-headings" aria-hidden="true">
                            <span>Sản phẩm</span><span>Đơn giá</span><span>Số lượng</span><span>Thành tiền</span>
                        </div>
                        <ul class="cart-lines">
                            <c:forEach items="${cart.lines}" var="line">
                                <c:set var="invalid" value="${editedVariantId eq line.variantId and not empty errors.quantity}"/>
                                <li class="cart-row">
                                    <div class="cart-product">
                                        <c:if test="${fn:startsWith(line.imageUrl, '/assets/') or fn:startsWith(line.imageUrl, '/media/')}">
                                            <c:url var="imageUrl" value="${line.imageUrl}"/>
                                            <img class="cart-image" src="${fn:escapeXml(imageUrl)}" alt="" width="64" height="64">
                                        </c:if>
                                        <div>
                                            <strong><c:out value="${line.productName}" default="Sản phẩm không còn khả dụng"/></strong>
                                            <c:if test="${not empty line.variantName}">
                                                <div class="cart-muted"><c:out value="${line.variantName}"/></div>
                                            </c:if>
                                            <c:if test="${not line.sellable}">
                                                <p class="cart-unavailable">Đã ngừng bán</p>
                                            </c:if>
                                            <c:if test="${line.sellable}">
                                                <c:choose>
                                                    <c:when test="${line.available eq 0}">
                                                        <p class="cart-unavailable">Tạm hết hàng</p>
                                                    </c:when>
                                                    <c:when test="${line.available lt line.quantity}">
                                                        <p class="cart-unavailable">Chỉ còn ${line.available} sản phẩm</p>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <div class="cart-muted">Còn ${line.available} sản phẩm</div>
                                                    </c:otherwise>
                                                </c:choose>
                                            </c:if>
                                            <form method="post" action="${fn:escapeXml(removeUrl)}">
                                                <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrfToken)}">
                                                <input type="hidden" name="variantId" value="${line.variantId}">
                                                <button class="cart-remove" type="submit">Xóa</button>
                                            </form>
                                        </div>
                                    </div>
                                    <div>
                                        <span class="cart-cell-label">Đơn giá</span>
                                        <c:choose>
                                            <c:when test="${not empty line.unitPrice}">
                                                <fmt:formatNumber value="${line.unitPrice}" maxFractionDigits="2"/> ₫
                                            </c:when>
                                            <c:otherwise>—</c:otherwise>
                                        </c:choose>
                                    </div>
                                    <div>
                                        <c:choose>
                                            <c:when test="${line.sellable}">
                                                <form class="cart-quantity" method="post" action="${fn:escapeXml(updateUrl)}">
                                                    <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrfToken)}">
                                                    <input type="hidden" name="variantId" value="${line.variantId}">
                                                    <label class="cart-cell-label" for="quantity-${line.variantId}">Số lượng</label>
                                                    <input id="quantity-${line.variantId}" name="quantity" type="text" inputmode="numeric"
                                                           pattern="[0-9]{1,2}" maxlength="2" required
                                                           aria-invalid="${invalid}"
                                                           <c:if test="${invalid}">aria-describedby="quantity-error-${line.variantId}"</c:if>
                                                           value="${fn:escapeXml(invalid ? editedQuantity : line.quantity)}">
                                                    <button class="cart-button cart-button-secondary" type="submit">Cập nhật</button>
                                                </form>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="cart-cell-label">Số lượng</span>
                                                <span>${line.quantity}</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                    <div class="cart-line-total">
                                        <span class="cart-cell-label">Thành tiền</span>
                                        <c:choose>
                                            <c:when test="${not empty line.lineTotal}">
                                                <fmt:formatNumber value="${line.lineTotal}" maxFractionDigits="2"/> ₫
                                            </c:when>
                                            <c:otherwise>—</c:otherwise>
                                        </c:choose>
                                    </div>
                                    <c:if test="${invalid}">
                                        <p class="cart-error" id="quantity-error-${line.variantId}" role="alert">
                                            <c:out value="${errors.quantity}"/>
                                        </p>
                                    </c:if>
                                </li>
                            </c:forEach>
                        </ul>
                    </div>
                    <aside class="cart-panel cart-summary" aria-labelledby="summary-title">
                        <h2 id="summary-title">Tóm tắt giỏ hàng</h2>
                        <dl>
                            <dt>Tạm tính</dt>
                            <dd><fmt:formatNumber value="${cart.subtotal}" maxFractionDigits="2"/> ₫</dd>
                        </dl>
                        <c:choose>
                            <c:when test="${guestCartView}">
                                <a class="cart-button" href="${fn:escapeXml(loginUrl)}">Đăng nhập</a>
                            </c:when>
                            <c:otherwise>
                                <a class="cart-button" href="${fn:escapeXml(checkoutUrl)}">Thanh toán</a>
                            </c:otherwise>
                        </c:choose>
                    </aside>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</t:layout>
