<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:url var="ordersUrl" value="/account/orders">
    <c:if test="${not empty param.page}"><c:param name="page" value="${param.page}"/></c:if>
</c:url>
<c:url var="cancelOrderUrl" value="/account/orders/cancel"/>
<c:url var="retryPaymentUrl" value="/account/payments/retry"/>
<c:url var="retryVnpayUrl" value="/account/payments/vnpay/retry"/>
<c:set var="order" value="${detail.summary}"/>
<c:set var="address" value="${detail.shippingAddress}"/>
<t:layout title="Chi tiết đơn hàng" extraCss="/assets/css/orders.css">
    <fmt:setLocale value="vi_VN"/>
    <c:set var="activeTab" value="orders"/>
    <div class="lu-account-shell">
        <%@ include file="/WEB-INF/views/fragments/account-sidebar.jspf" %>
        <section class="orders-page account-orders" aria-labelledby="receipt-title">
            <nav class="orders-breadcrumb" aria-label="Điều hướng">
                <a href="${fn:escapeXml(ordersUrl)}">Đơn hàng của tôi</a>
                <span aria-hidden="true">/</span>
                <span aria-current="page">Chi tiết đơn hàng</span>
            </nav>
            <h1 id="receipt-title">Đơn <c:out value="${order.orderCode}"/></h1>
            <div class="order-heading-meta">
                <span class="order-badge status-${order.status}"><c:out value="${order.statusLabel}"/></span>
                <time class="orders-muted" datetime="${fn:escapeXml(order.createdAt)}"><c:out
                    value="${order.createdAtLabel}"/></time>
            </div>
            <div class="order-detail-columns">
                <div class="orders-stack">
                    <section class="order-panel" aria-labelledby="order-items-title">
                        <h2 id="order-items-title">Sản phẩm trong đơn</h2>
                        <ul class="order-rows">
                            <c:forEach items="${detail.items}" var="item">
                                <li>
                                    <div>
                                        <c:choose>
                                            <c:when test="${item.productAvailable}">
                                                <c:url var="productUrl" value="/product">
                                                    <c:param name="slug" value="${item.productSlug}"/>
                                                </c:url>
                                                <strong><a class="order-item-link" href="${fn:escapeXml(productUrl)}"><c:out value="${item.productName}"/></a></strong>
                                            </c:when>
                                            <c:otherwise>
                                                <strong><c:out value="${item.productName}"/></strong>
                                            </c:otherwise>
                                        </c:choose>
                                        <div class="orders-muted"><c:out value="${item.variantName}"/>
                                            · SKU <c:out value="${item.sku}"/></div>
                                        <div><fmt:formatNumber value="${item.unitPrice}"/> ₫ × ${item.quantity}</div>
                                        <c:if test="${detail.completed and item.productAvailable}">
                                            <div>
                                                <a class="order-review-link" href="${fn:escapeXml(productUrl)}#product-reviews">Đánh giá sản phẩm</a>
                                            </div>
                                        </c:if>
                                    </div>
                                    <strong class="order-total"><fmt:formatNumber value="${item.lineTotal}"/> ₫</strong>
                                </li>
                            </c:forEach>
                        </ul>
                    </section>
                    <section class="order-panel" aria-labelledby="order-address-title">
                        <h2 id="order-address-title">Địa chỉ và giao hàng</h2>
                        <address class="order-address">
                            <strong><c:out value="${address.receiverName}"/></strong>
                            <span><c:out value="${address.receiverPhone}"/></span>
                            <span><c:out value="${address.street}"/>, <c:out value="${address.ward}"/><c:if
                                test="${not empty address.province}">, <c:out value="${address.province}"/></c:if></span>
                        </address>
                        <p><c:out value="${detail.shippingMethod}"/></p>
                        <c:if test="${not empty detail.note}">
                            <p class="orders-muted order-note">Ghi chú: <c:out value="${detail.note}"/></p>
                        </c:if>
                    </section>
                    <section class="order-panel" aria-labelledby="order-payment-title">
                        <h2 id="order-payment-title">Các lần thanh toán</h2>
                        <c:if test="${not empty detail.pendingBankTransferAmount}">
                            <c:choose>
                                <c:when test="${not empty bankTransferAccount}">
                                    <dl class="order-facts">
                                        <dt>Ngân hàng</dt><dd><c:out value="${bankTransferAccount.bankName}"/></dd>
                                        <dt>Số tài khoản</dt><dd><c:out value="${bankTransferAccount.accountNumber}"/></dd>
                                        <dt>Chủ tài khoản</dt><dd><c:out value="${bankTransferAccount.accountHolder}"/></dd>
                                        <dt>Số tiền chuyển</dt>
                                        <dd><fmt:formatNumber value="${detail.pendingBankTransferAmount}"/> ₫</dd>
                                        <dt>Nội dung chuyển</dt><dd><c:out value="${order.orderCode}"/></dd>
                                    </dl>
                                    <p class="orders-muted">Đơn sẽ được xử lý sau khi cửa hàng xác nhận đã nhận tiền.</p>
                                </c:when>
                                <c:otherwise>
                                    <p class="alert alert-warning">Vui lòng liên hệ cửa hàng để nhận thông tin chuyển khoản.</p>
                                </c:otherwise>
                            </c:choose>
                        </c:if>
                        <c:if test="${detail.awaitingRefund}">
                            <p class="alert alert-warning">Khoản đã thanh toán đang chờ hoàn tiền.</p>
                        </c:if>
                        <c:choose>
                            <c:when test="${empty detail.payments}"><p class="orders-muted">Chưa có thanh toán.</p></c:when>
                            <c:otherwise>
                                <ul class="order-rows">
                                    <c:forEach items="${detail.payments}" var="payment">
                                        <li>
                                            <div><strong><c:out value="${payment.methodLabel}"/></strong>
                                                <div><fmt:formatNumber value="${payment.amount}"/> ₫</div></div>
                                            <span class="order-badge status-${payment.status}"><c:out
                                                value="${payment.statusLabel}"/></span>
                                        </li>
                                    </c:forEach>
                                </ul>
                            </c:otherwise>
                        </c:choose>
                        <c:if test="${detail.bankTransferRetryable}">
                            <form class="order-admin-update" method="post" action="${retryPaymentUrl}" data-submit-once>
                                <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrfToken)}">
                                <input type="hidden" name="orderId" value="${order.id}">
                                <button type="submit" class="btn btn-outline">Thử lại chuyển khoản</button>
                            </form>
                        </c:if>
                        <c:if test="${detail.vnpayPayable}">
                            <c:choose>
                                <c:when test="${vnpayEnabled}">
                                    <form class="order-admin-update" method="post" action="${retryVnpayUrl}" data-submit-once>
                                        <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrfToken)}">
                                        <input type="hidden" name="orderId" value="${order.id}">
                                        <button type="submit" class="btn btn-primary">
                                            ${detail.vnpayPending ? 'Tiếp tục thanh toán qua VNPAY' : 'Thanh toán lại qua VNPAY'}
                                        </button>
                                    </form>
                                </c:when>
                                <c:otherwise>
                                    <p class="alert alert-warning">Cổng thanh toán VNPAY hiện chưa khả dụng. Bạn có thể hủy đơn hàng hoặc liên hệ cửa hàng.</p>
                                </c:otherwise>
                            </c:choose>
                        </c:if>
                    </section>
                </div>
                <aside class="order-panel order-summary" aria-labelledby="order-total-title">
                    <h2 id="order-total-title">Tổng tiền đơn hàng</h2>
                    <dl>
                        <dt>Tiền hàng</dt>
                        <dd><fmt:formatNumber value="${order.subtotal}"/> ₫</dd>
                        <c:if test="${not empty detail.couponCode}">
                            <dt>Giảm giá <c:out value="${detail.couponCode}"/></dt>
                            <dd>−<fmt:formatNumber value="${order.discountAmount}"/> ₫</dd>
                        </c:if>
                        <dt>Phí giao hàng</dt>
                        <dd><fmt:formatNumber value="${order.shippingFee}"/> ₫</dd>
                        <dt class="order-summary-total">Tổng cộng</dt>
                        <dd class="order-summary-total"><fmt:formatNumber value="${order.finalTotal}"/> ₫</dd>
                    </dl>
                    <c:if test="${detail.cancelableByCustomer}">
                        <details class="order-cancel">
                            <summary class="btn btn-outline">Hủy đơn hàng</summary>
                            <form method="post" action="${fn:escapeXml(cancelOrderUrl)}" data-submit-once>
                                <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrfToken)}">
                                <input type="hidden" name="id" value="${order.id}">
                                <p>Nếu đơn đã được thanh toán, nhân viên sẽ xử lý hoàn tiền.</p>
                                <button type="submit" class="btn btn-danger">Xác nhận hủy</button>
                            </form>
                        </details>
                    </c:if>
                </aside>
            </div>
        </section>
    </div>
</t:layout>
