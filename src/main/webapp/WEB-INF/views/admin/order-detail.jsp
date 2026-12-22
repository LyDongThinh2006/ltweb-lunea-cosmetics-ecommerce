<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="detail" value="${orderView.detail}"/>
<c:set var="order" value="${detail.summary}"/>
<c:set var="address" value="${detail.shippingAddress}"/>
<c:set var="nextStatus" value="${orderView.nextPreparationStatus}"/>
<c:set var="pendingCodAmount" value="${orderView.pendingCodAmount}"/>
<c:url var="ordersUrl" value="/admin/orders"/>
<c:url var="updateUrl" value="/admin/orders/update"/>
<c:url var="completeUrl" value="/admin/orders/complete"/>
<c:url var="completeBankOrderUrl" value="/admin/orders/complete-bank-transfer"/>
<c:url var="cancelUrl" value="/admin/orders/cancel"/>
<t:layout title="Chi tiết đơn hàng" admin="true" activeNav="orders" extraCss="/assets/css/orders.css">
    <fmt:setLocale value="vi_VN"/>
    <section class="orders-page admin-orders" aria-labelledby="admin-order-title">
        <div class="page-toolbar">
            <div>
                <h1 id="admin-order-title">Đơn <c:out value="${order.orderCode}"/></h1>
                <span class="order-badge status-${order.status}"><c:out value="${order.statusLabel}"/></span>
            </div>
            <a class="btn btn-outline" href="${ordersUrl}">Danh sách đơn hàng</a>
        </div>

        <div class="order-detail-columns">
            <div class="orders-stack">
                <section class="order-panel" aria-labelledby="admin-order-info">
                    <h2 id="admin-order-info">Thông tin đơn hàng</h2>
                    <dl class="order-facts">
                        <dt>Khách hàng</dt><dd><c:out value="${orderView.customerName}"/></dd>
                        <dt>Ngày đặt</dt><dd><c:out value="${order.createdAtLabel}"/></dd>
                        <dt>Nhân viên xử lý</dt><dd><c:out value="${orderView.staffName}" default="Chưa có"/></dd>
                        <dt>Người nhận</dt>
                        <dd><c:out value="${address.receiverName}"/> · <c:out value="${address.receiverPhone}"/></dd>
                        <dt>Địa chỉ giao hàng</dt>
                        <dd><c:out value="${address.street}"/>, <c:out value="${address.ward}"/><c:if
                                test="${not empty address.province}">, <c:out value="${address.province}"/></c:if></dd>
                        <dt>Vận chuyển</dt><dd><c:out value="${detail.shippingMethod}"/></dd>
                        <c:if test="${not empty detail.note}">
                            <dt>Ghi chú của khách</dt><dd class="order-note"><c:out value="${detail.note}"/></dd>
                        </c:if>
                    </dl>
                </section>
                <section class="order-panel" aria-labelledby="admin-order-items">
                    <h2 id="admin-order-items">Sản phẩm trong đơn</h2>
                    <ul class="order-rows">
                        <c:forEach items="${detail.items}" var="item">
                            <li>
                                <div>
                                    <strong><c:out value="${item.productName}"/></strong>
                                    <div class="orders-muted"><c:out value="${item.variantName}"/>
                                        · SKU <c:out value="${item.sku}"/></div>
                                    <div><fmt:formatNumber value="${item.unitPrice}"/> ₫ × ${item.quantity}</div>
                                </div>
                                <strong class="order-total"><fmt:formatNumber value="${item.lineTotal}"/> ₫</strong>
                            </li>
                        </c:forEach>
                    </ul>
                </section>
            </div>

            <div class="orders-stack">
                <section class="order-panel order-summary" aria-labelledby="admin-order-total">
                    <h2 id="admin-order-total">Tổng tiền đơn hàng</h2>
                    <dl>
                        <dt>Tiền hàng</dt><dd><fmt:formatNumber value="${order.subtotal}"/> ₫</dd>
                        <c:if test="${not empty detail.couponCode}">
                            <dt>Giảm giá <c:out value="${detail.couponCode}"/></dt>
                            <dd>−<fmt:formatNumber value="${order.discountAmount}"/> ₫</dd>
                        </c:if>
                        <dt>Phí giao hàng</dt><dd><fmt:formatNumber value="${order.shippingFee}"/> ₫</dd>
                        <dt class="order-summary-total">Phải thu</dt>
                        <dd class="order-summary-total"><fmt:formatNumber value="${order.finalTotal}"/> ₫</dd>
                    </dl>
                    <c:if test="${not empty nextStatus}">
                        <form class="order-admin-update" method="post" action="${updateUrl}"
                              data-confirm="Xác nhận chuyển trạng thái đơn hàng?" data-submit-once>
                            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                            <input type="hidden" name="orderId" value="${order.id}">
                            <input type="hidden" name="nextStatus" value="${nextStatus}">
                            <button class="btn btn-primary" type="submit">
                                ${nextStatus == 'PACKING' ? 'Xác nhận và đóng gói' : 'Bàn giao vận chuyển'}
                            </button>
                        </form>
                    </c:if>
                    <c:if test="${not empty pendingCodAmount}">
                        <form class="order-admin-update" method="post" action="${completeUrl}" data-submit-once>
                            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                            <input type="hidden" name="orderId" value="${order.id}">
                            <div class="form-group">
                                <label class="form-label" for="received-amount">Số tiền thực thu COD (₫)</label>
                                <input type="text" inputmode="decimal" maxlength="16" required
                                       class="form-control ${not empty errors.receivedAmount ? 'is-invalid' : ''}"
                                       id="received-amount" name="receivedAmount"
                                       aria-invalid="${not empty errors.receivedAmount}"
                                       aria-describedby="cod-amount-help${not empty errors.receivedAmount ? ' cod-amount-error' : ''}"
                                       value="<c:out value='${codForm.receivedAmount}'/>">
                                <p class="orders-muted" id="cod-amount-help">
                                    COD phải thu <fmt:formatNumber value="${pendingCodAmount}"/> ₫.
                                    Nhập số tiền đã thu, không dùng dấu phân cách hàng nghìn.
                                </p>
                                <c:if test="${not empty errors.receivedAmount}">
                                    <p id="cod-amount-error" class="alert alert-danger" role="alert"><c:out
                                            value="${errors.receivedAmount}"/></p>
                                </c:if>
                            </div>
                            <button class="btn btn-primary" type="submit">Xác nhận thu tiền và hoàn tất đơn</button>
                        </form>
                    </c:if>
                    <c:if test="${orderView.paidBankOrderCompletable}">
                        <form class="order-admin-update" method="post" action="${completeBankOrderUrl}" data-submit-once>
                            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                            <input type="hidden" name="orderId" value="${order.id}">
                            <button class="btn btn-primary" type="submit">Hoàn tất đơn đã chuyển khoản</button>
                        </form>
                    </c:if>
                    <c:if test="${orderView.cancelableByStaff}">
                        <details class="order-cancel">
                            <summary class="btn btn-outline">Hủy đơn hàng</summary>
                            <form method="post" action="${cancelUrl}" data-submit-once>
                                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                                <input type="hidden" name="orderId" value="${order.id}">
                                <p>Nếu đã thu tiền, đơn sẽ được đánh dấu chờ hoàn tiền.</p>
                                <button class="btn btn-danger" type="submit">Xác nhận hủy</button>
                            </form>
                        </details>
                    </c:if>
                </section>
                <section class="order-panel" aria-labelledby="admin-order-payments">
                    <h2 id="admin-order-payments">Các lần thanh toán</h2>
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
                                            <div><fmt:formatNumber value="${payment.amount}"/> ₫</div>
                                            <c:set var="awaitingRefund" value="${detail.awaitingRefund
                                                    and payment.status == 'COMPLETED'}"/>
                                            <c:if test="${awaitingRefund or (order.status == 'WAITING_PAYMENT'
                                                    and payment.status == 'PENDING' and payment.method == 'BANK_TRANSFER')}">
                                                <c:url var="confirmUrl" value="/admin/payments/confirm">
                                                    <c:param name="orderId" value="${order.id}"/>
                                                    <c:param name="paymentId" value="${payment.id}"/>
                                                </c:url>
                                                <a class="order-admin-link" href="<c:out value='${confirmUrl}'/>">
                                                    ${awaitingRefund ? 'Xác nhận hoàn tiền' : 'Xử lý chuyển khoản'}</a>
                                            </c:if>
                                        </div>
                                        <span class="order-badge status-${payment.status}"><c:out
                                                value="${payment.statusLabel}"/></span>
                                    </li>
                                </c:forEach>
                            </ul>
                        </c:otherwise>
                    </c:choose>
                </section>
            </div>
        </div>
    </section>
</t:layout>
