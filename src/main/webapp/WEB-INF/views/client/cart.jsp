<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:url var="homeUrl" value="/home"/>
<c:url var="productsUrl" value="/products"/>
<c:url var="updateUrl" value="/cart/update"/>
<c:url var="removeUrl" value="/cart/remove"/>
<c:url var="checkoutUrl" value="/account/checkout"/>
<c:url var="loginUrl" value="/auth/login">
    <c:param name="returnUrl" value="/account/checkout"/>
</c:url>
<t:layout title="Giỏ hàng" extraCss="/assets/css/cart.css">
    <fmt:setLocale value="vi_VN"/>
    <section class="container cart-page" aria-labelledby="cart-title">
        <nav class="cart-breadcrumb" aria-label="Điều hướng">
            <a href="${fn:escapeXml(homeUrl)}">Trang chủ</a>
            <span aria-hidden="true">/</span>
            <span aria-current="page">Giỏ hàng</span>
        </nav>
        <div class="cart-heading">
            <span class="storefront-kicker">THE BEAUTY BAG</span>
            <h1 id="cart-title">Giỏ hàng của bạn</h1>
            <p class="cart-muted">
                <c:choose>
                    <c:when test="${guestCartView}">Giỏ vãng lai · Đăng nhập để thanh toán.</c:when>
                    <c:otherwise>Kiểm tra sản phẩm và số lượng trước khi thanh toán.</c:otherwise>
                </c:choose>
            </p>
        </div>

        <c:if test="${not empty errors.variantId}">
            <p class="cart-error" role="alert"><c:out value="${errors.variantId}"/></p>
        </c:if>
        <c:if test="${empty editedVariantId and not empty errors.quantity}">
            <p class="cart-error" role="alert"><c:out value="${errors.quantity}"/></p>
        </c:if>

        <c:choose>
            <c:when test="${empty cart.lines}">
                <div class="cart-panel cart-empty">
                    <span class="cart-empty-moon" aria-hidden="true">☾</span>
                    <h2>Giỏ hàng đang trống</h2>
                    <p class="cart-muted">Thêm một chút dịu dàng vào chu trình làm đẹp của bạn.</p>
                    <a class="cart-button storefront-button" href="${fn:escapeXml(productsUrl)}">Tiếp tục mua sắm</a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="cart-columns">
                    <section class="cart-panel cart-items" aria-labelledby="cart-items-title">
                        <h2 id="cart-items-title">Sản phẩm đã chọn</h2>
                        <table class="data-table responsive-data-table cart-table" aria-labelledby="cart-items-title">
                            <thead>
                                <tr><th scope="col">Sản phẩm</th><th scope="col">Đơn giá</th>
                                    <th scope="col">Số lượng</th><th scope="col">Thành tiền</th></tr>
                            </thead>
                            <tbody>
                                <c:forEach items="${cart.lines}" var="line">
                                    <c:set var="invalid" value="${editedVariantId eq line.variantId and not empty errors.quantity}"/>
                                    <tr>
                                        <td data-label="Sản phẩm">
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
                                                    <form method="post" action="${fn:escapeXml(removeUrl)}" data-submit-once>
                                                        <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrfToken)}">
                                                        <input type="hidden" name="variantId" value="${line.variantId}">
                                                        <button class="cart-remove" type="submit">Xóa</button>
                                                    </form>
                                                </div>
                                            </div>
                                        </td>
                                        <td data-label="Đơn giá">
                                            <c:choose>
                                                <c:when test="${not empty line.unitPrice}">
                                                    <fmt:formatNumber value="${line.unitPrice}" maxFractionDigits="2"/> ₫
                                                </c:when>
                                                <c:otherwise>—</c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td data-label="Số lượng">
                                            <c:choose>
                                                <c:when test="${line.sellable}">
                                                    <form class="cart-quantity" method="post" action="${fn:escapeXml(updateUrl)}" data-submit-once>
                                                        <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrfToken)}">
                                                        <input type="hidden" name="variantId" value="${line.variantId}">
                                                        <label class="sr-only" for="quantity-${line.variantId}">Số lượng</label>
                                                        <input id="quantity-${line.variantId}" name="quantity" type="text" inputmode="numeric"
                                                               pattern="[0-9]{1,2}" maxlength="2" required
                                                               aria-invalid="${invalid}"
                                                               <c:if test="${invalid}">aria-describedby="quantity-error-${line.variantId}"</c:if>
                                                               value="${fn:escapeXml(invalid ? editedQuantity : line.quantity)}">
                                                        <button class="cart-button cart-button-secondary" type="submit">Cập nhật</button>
                                                    </form>
                                                </c:when>
                                                <c:otherwise>
                                                    <span>${line.quantity}</span>
                                                </c:otherwise>
                                            </c:choose>
                                            <c:if test="${invalid}">
                                                <p class="cart-error" id="quantity-error-${line.variantId}" role="alert">
                                                    <c:out value="${errors.quantity}"/>
                                                </p>
                                            </c:if>
                                        </td>
                                        <td class="cart-line-total" data-label="Thành tiền">
                                            <c:choose>
                                                <c:when test="${not empty line.lineTotal}">
                                                    <fmt:formatNumber value="${line.lineTotal}" maxFractionDigits="2"/> ₫
                                                </c:when>
                                                <c:otherwise>—</c:otherwise>
                                            </c:choose>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </section>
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
