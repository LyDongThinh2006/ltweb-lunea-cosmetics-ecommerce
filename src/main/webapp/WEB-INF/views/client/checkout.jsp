<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:url var="cartUrl" value="/cart"/>
<c:url var="checkoutUrl" value="/account/checkout"/>
<t:layout title="Thanh toán" extraCss="/assets/css/checkout.css">
    <fmt:setLocale value="vi_VN"/>
    <section class="container cart-page checkout-page" aria-labelledby="checkout-title">
        <nav class="cart-breadcrumb" aria-label="Điều hướng">
            <a href="${fn:escapeXml(cartUrl)}">Giỏ hàng</a>
            <span aria-hidden="true">/</span>
            <span aria-current="page">Thanh toán</span>
        </nav>
        <h1 id="checkout-title">Thanh toán</h1>
        <c:if test="${not empty checkoutError}">
            <p class="cart-error" role="alert"><c:out value="${checkoutError}"/></p>
        </c:if>
        <c:choose>
            <c:when test="${empty checkout.cart.lines}">
                <div class="cart-panel cart-empty">
                    <h2>Giỏ hàng đang trống</h2>
                    <a class="cart-button" href="${fn:escapeXml(cartUrl)}">Về giỏ hàng</a>
                </div>
            </c:when>
            <c:otherwise>
                <form class="cart-columns" method="post" action="${fn:escapeXml(checkoutUrl)}" data-submit-once>
                    <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrfToken)}">
                    <input type="hidden" name="checkoutToken" value="${fn:escapeXml(checkoutToken)}">
                    <button type="submit" name="action" value="preview" formnovalidate hidden>Cập nhật tóm tắt đơn hàng</button>
                    <div class="checkout-sections">
                        <fieldset class="cart-panel">
                            <legend>Địa chỉ nhận hàng</legend>
                            <c:choose>
                                <c:when test="${empty checkout.addresses}">
                                    <p class="cart-muted">Bạn chưa có địa chỉ nhận hàng khả dụng.</p>
                                </c:when>
                                <c:otherwise>
                                    <c:forEach items="${checkout.addresses}" var="address">
                                        <label class="checkout-choice">
                                            <input type="radio" name="addressId" value="${address.id}" required
                                                <c:if test="${not empty checkout.selectedAddress and checkout.selectedAddress.id eq address.id}">checked</c:if>>
                                            <span>
                                                <strong><c:out value="${address.receiverName}"/></strong>
                                                <span class="cart-muted"><c:out value="${address.receiverPhone}"/></span>
                                                <span class="checkout-address">
                                                    <c:out value="${address.street}"/>, <c:out value="${address.ward}"/><c:if
                                                    test="${not empty address.province}">, <c:out value="${address.province}"/></c:if>
                                                </span>
                                            </span>
                                        </label>
                                    </c:forEach>
                                </c:otherwise>
                            </c:choose>
                            <div class="checkout-address-actions">
                                <button class="cart-button cart-button-secondary" type="submit"
                                        name="action" value="addAddress" formnovalidate>Thêm địa chỉ</button>
                                <c:if test="${not empty checkout.addresses}">
                                    <button class="cart-button cart-button-secondary" type="submit"
                                            name="action" value="manageAddresses" formnovalidate>Sửa địa chỉ đã lưu</button>
                                </c:if>
                            </div>
                            <c:if test="${not empty errors.addressId}">
                                <p class="cart-error" role="alert"><c:out value="${errors.addressId}"/></p>
                            </c:if>
                        </fieldset>

                        <fieldset class="cart-panel">
                            <legend>Vận chuyển</legend>
                            <c:choose>
                                <c:when test="${empty checkout.shippingMethods}">
                                    <p class="cart-muted">Hiện chưa có phương thức giao hàng khả dụng.</p>
                                </c:when>
                                <c:otherwise>
                                    <c:forEach items="${checkout.shippingMethods}" var="method">
                                        <label class="checkout-choice">
                                            <input type="radio" name="shippingMethodId" value="${method.id}" required
                                                <c:if test="${not empty checkout.selectedShipping and checkout.selectedShipping.id eq method.id}">checked</c:if>>
                                            <span>
                                                <strong><c:out value="${method.name}"/></strong>
                                                <span class="cart-muted">Dự kiến ${method.estimatedDays} ngày</span>
                                            </span>
                                            <strong class="checkout-fee"><fmt:formatNumber value="${method.baseFee}"/> ₫</strong>
                                        </label>
                                    </c:forEach>
                                    <c:if test="${fn:length(checkout.shippingMethods) gt 1}">
                                        <button class="cart-button cart-button-secondary" type="submit"
                                                name="action" value="preview" formnovalidate>Cập nhật phí giao hàng</button>
                                    </c:if>
                                </c:otherwise>
                            </c:choose>
                            <c:if test="${not empty errors.shippingMethodId}">
                                <p class="cart-error" role="alert"><c:out value="${errors.shippingMethodId}"/></p>
                            </c:if>
                        </fieldset>

                        <fieldset class="cart-panel">
                            <legend>Phương thức thanh toán</legend>
                            <label class="checkout-choice">
                                <input type="radio" name="paymentMethod" value="COD" required
                                    <c:if test="${selectedPaymentMethod eq 'COD'}">checked</c:if>>
                                <span><strong>Thanh toán khi nhận hàng</strong></span>
                            </label>
                            <c:if test="${bankTransferEnabled}">
                                <label class="checkout-choice">
                                    <input type="radio" name="paymentMethod" value="BANK_TRANSFER" required
                                        <c:if test="${selectedPaymentMethod eq 'BANK_TRANSFER'}">checked</c:if>>
                                    <span>
                                        <strong>Chuyển khoản ngân hàng</strong>
                                        <span class="cart-muted">Xem thông tin chuyển khoản sau khi đặt đơn.</span>
                                    </span>
                                </label>
                            </c:if>
                            <c:if test="${vnpayEnabled}">
                                <label class="checkout-choice">
                                    <input type="radio" name="paymentMethod" value="VNPAY" required
                                        <c:if test="${selectedPaymentMethod eq 'VNPAY'}">checked</c:if>>
                                    <span>
                                        <strong>Thanh toán qua VNPAY</strong>
                                        <span class="cart-muted">Chuyển sang cổng VNPAY để thanh toán trực tuyến.</span>
                                    </span>
                                </label>
                            </c:if>
                            <c:if test="${not empty errors.paymentMethod}">
                                <p class="cart-error" role="alert"><c:out value="${errors.paymentMethod}"/></p>
                            </c:if>
                        </fieldset>

                        <section class="cart-panel" aria-labelledby="checkout-coupon-title">
                            <h2 id="checkout-coupon-title">Mã giảm giá và ghi chú</h2>
                            <label for="checkout-coupon">Mã giảm giá</label>
                            <div class="checkout-coupon-entry">
                                <input id="checkout-coupon" name="couponCode" maxlength="30" autocomplete="off"
                                       value="${fn:escapeXml(couponCode)}"
                                    <c:if test="${not empty errors.couponCode or not empty couponError}">
                                       aria-invalid="true" aria-describedby="checkout-coupon-error"
                                    </c:if>>
                                <button class="cart-button cart-button-secondary" type="submit"
                                        name="action" value="applyCoupon" formnovalidate>Áp dụng</button>
                            </div>
                            <c:if test="${not empty errors.couponCode or not empty couponError}">
                                <p class="cart-error" id="checkout-coupon-error" role="alert"><c:out
                                    value="${empty errors.couponCode ? couponError : errors.couponCode}"/></p>
                            </c:if>
                            <c:if test="${not empty couponCode}">
                                <div class="checkout-coupon-status">
                                    <c:if test="${not empty checkout.appliedCouponCode and empty errors.couponCode}">
                                        <span>Đã áp dụng <strong><c:out value="${checkout.appliedCouponCode}"/></strong></span>
                                    </c:if>
                                    <button class="cart-button cart-button-secondary" type="submit"
                                            name="action" value="removeCoupon" formnovalidate>Bỏ mã</button>
                                </div>
                            </c:if>
                            <label for="checkout-note">Ghi chú cho đơn hàng</label>
                            <textarea id="checkout-note" name="note" rows="3" maxlength="500"
                                      aria-invalid="${not empty errors.note}"
                                      ${not empty errors.note ? 'aria-describedby="checkout-note-error"' : ''}><c:out value="${checkoutNote}"/></textarea>
                            <c:if test="${not empty errors.note}">
                                <p class="cart-error" role="alert" id="checkout-note-error"><c:out value="${errors.note}"/></p>
                            </c:if>
                        </section>
                    </div>

                    <aside class="cart-panel cart-summary" aria-labelledby="checkout-summary-title">
                        <h2 id="checkout-summary-title">Tóm tắt đơn hàng</h2>
                        <ul class="checkout-lines">
                            <c:forEach items="${checkout.cart.lines}" var="line">
                                <li>
                                    <div>
                                        <c:out value="${line.productName}" default="Sản phẩm không còn khả dụng"/>
                                        <span class="cart-muted">×${line.quantity}</span>
                                        <c:if test="${not empty line.variantName}">
                                            <div class="cart-muted"><c:out value="${line.variantName}"/></div>
                                        </c:if>
                                    </div>
                                    <c:if test="${not empty line.lineTotal}">
                                        <strong><fmt:formatNumber value="${line.lineTotal}"/> ₫</strong>
                                    </c:if>
                                </li>
                            </c:forEach>
                        </ul>
                        <dl class="checkout-totals">
                            <dt>Tạm tính</dt>
                            <dd><fmt:formatNumber value="${checkout.subtotal}"/> ₫</dd>
                            <c:if test="${not empty checkout.appliedCouponCode}">
                                <dt>Giảm giá</dt>
                                <dd>−<fmt:formatNumber value="${checkout.discountAmount}"/> ₫</dd>
                            </c:if>
                            <dt>Phí giao hàng</dt>
                            <dd>
                                <c:choose>
                                    <c:when test="${not empty checkout.shippingFee}">
                                        <fmt:formatNumber value="${checkout.shippingFee}"/> ₫
                                    </c:when>
                                    <c:otherwise>—</c:otherwise>
                                </c:choose>
                            </dd>
                            <dt class="checkout-final">Tổng thanh toán</dt>
                            <dd class="checkout-final">
                                <c:choose>
                                    <c:when test="${not empty checkout.finalTotal}">
                                        <fmt:formatNumber value="${checkout.finalTotal}"/> ₫
                                    </c:when>
                                    <c:otherwise>—</c:otherwise>
                                </c:choose>
                            </dd>
                        </dl>
                        <c:forEach items="${errors}" var="error">
                            <c:if test="${error.key ne 'addressId' and error.key ne 'shippingMethodId'
                                    and error.key ne 'note' and error.key ne 'couponCode' and error.key ne 'paymentMethod'}">
                                <p class="cart-error" role="alert"><c:out value="${error.value}"/></p>
                            </c:if>
                        </c:forEach>
                        <c:choose>
                            <c:when test="${not checkout.cartReady}">
                                <p class="cart-error">Kiểm tra lại sản phẩm và số lượng trong giỏ.</p>
                                <a class="cart-button" href="${fn:escapeXml(cartUrl)}">Về giỏ hàng</a>
                            </c:when>
                            <c:when test="${not empty checkout.addresses and not empty checkout.shippingMethods}">
                                <button class="cart-button" type="submit" data-submit-message="Đang đặt hàng…">Đặt hàng</button>
                            </c:when>
                        </c:choose>
                        <span class="cart-muted" role="status" data-submit-status></span>
                    </aside>
                </form>
            </c:otherwise>
        </c:choose>
    </section>
</t:layout>
