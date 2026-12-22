<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:url var="listUrl" value="/admin/payments"/>
<c:url var="confirmUrl" value="/admin/payments/confirm"/>
<c:url var="failUrl" value="/admin/payments/fail"/>
<c:url var="refundUrl" value="/admin/payments/refund"/>
<c:url var="orderUrl" value="/admin/orders/detail">
    <c:param name="id" value="${payment.orderId}"/>
</c:url>
<c:set var="paymentTitle" value="${payment.awaitingRefund or payment.status == 'REFUNDED'
        ? 'Xác nhận hoàn tiền' : 'Xử lý chuyển khoản'}"/>
<t:layout title="${paymentTitle}" admin="true" activeNav="payments" extraCss="/assets/css/orders.css">
    <fmt:setLocale value="vi_VN"/>
    <section class="orders-page admin-orders" aria-labelledby="confirm-transfer-title">
        <div class="page-toolbar">
            <h1 id="confirm-transfer-title"><c:out value="${paymentTitle}"/></h1>
            <a class="btn btn-outline" href="${listUrl}">Danh sách thanh toán</a>
        </div>
        <div class="order-panel">
            <dl class="order-facts">
                <dt>Đơn hàng</dt><dd><a class="order-admin-link" href="${orderUrl}"><c:out value="${payment.orderCode}"/></a></dd>
                <dt>Phương thức</dt><dd><c:out value="${payment.method.label}"/></dd>
                <dt>Số tiền</dt><dd><fmt:formatNumber value="${payment.amount}"/> ₫</dd>
                <dt>Trạng thái thanh toán</dt>
                <dd><c:out value="${payment.awaitingRefund ? 'Cần hoàn tiền' : payment.status.label}"/></dd>
            </dl>
            <c:choose>
                <c:when test="${payment.confirmableBankTransfer}">
                    <form class="order-admin-update" method="post" action="${confirmUrl}" data-submit-once>
                        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                        <input type="hidden" name="orderId" value="${payment.orderId}">
                        <input type="hidden" name="paymentId" value="${payment.id}">
                        <div class="form-group">
                            <label class="form-label" for="transfer-amount">Số tiền thực nhận (₫)</label>
                            <input class="form-control ${not empty errors.receivedAmount ? 'is-invalid' : ''}"
                                   id="transfer-amount" name="receivedAmount" type="text"
                                   inputmode="decimal" maxlength="16" required
                                   aria-invalid="${not empty errors.receivedAmount}"
                                   aria-describedby="transfer-help${empty errors.receivedAmount
                                           ? '' : ' transfer-error'}"
                                   value="<c:out value='${transferForm.receivedAmount}'/>">
                            <p class="orders-muted" id="transfer-help">
                                Nhập số tiền đã nhận, không dùng dấu phân cách hàng nghìn.
                            </p>
                            <c:if test="${not empty errors.receivedAmount}">
                                <p class="alert alert-danger" id="transfer-error" role="alert"><c:out
                                    value="${errors.receivedAmount}"/></p>
                            </c:if>
                        </div>
                        <div class="form-group">
                            <label class="form-label" for="transaction-code">Mã giao dịch ngân hàng</label>
                            <input class="form-control ${not empty errors.transactionCode ? 'is-invalid' : ''}"
                                   id="transaction-code" name="transactionCode" type="text"
                                   aria-invalid="${not empty errors.transactionCode}"
                                   <c:if test="${not empty errors.transactionCode}">
                                       aria-describedby="transaction-error"
                                   </c:if>
                                   maxlength="100" required value="<c:out value='${transferForm.transactionCode}'/>">
                            <c:if test="${not empty errors.transactionCode}">
                                <p class="alert alert-danger" id="transaction-error" role="alert"><c:out
                                    value="${errors.transactionCode}"/></p>
                            </c:if>
                        </div>
                        <button class="btn btn-primary" type="submit">Xác nhận đã nhận tiền</button>
                    </form>
                    <details class="order-cancel">
                        <summary class="btn btn-outline">Đánh dấu thất bại</summary>
                        <form method="post" action="${failUrl}" data-submit-once>
                            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                            <input type="hidden" name="orderId" value="${payment.orderId}">
                            <input type="hidden" name="paymentId" value="${payment.id}">
                            <p>Xác nhận sau khi đã đối chiếu và chưa nhận được khoản chuyển.</p>
                            <button class="btn btn-danger" type="submit">Xác nhận thất bại</button>
                        </form>
                    </details>
                </c:when>
                <c:when test="${payment.awaitingRefund}">
                    <form class="order-admin-update" method="post" action="${refundUrl}" data-submit-once>
                        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                        <input type="hidden" name="orderId" value="${payment.orderId}">
                        <input type="hidden" name="paymentId" value="${payment.id}">
                        <div class="form-group">
                            <label class="form-label" for="refunded-amount">Số tiền đã hoàn (₫)</label>
                            <input class="form-control ${not empty errors.refundedAmount ? 'is-invalid' : ''}"
                                   id="refunded-amount" name="refundedAmount" type="text"
                                   inputmode="decimal" maxlength="16" required
                                   aria-invalid="${not empty errors.refundedAmount}"
                                   aria-describedby="refund-help${empty errors.refundedAmount ? '' : ' refund-error'}"
                                   value="<c:out value='${refundForm.refundedAmount}'/>">
                            <p class="orders-muted" id="refund-help">
                                Chỉ xác nhận sau khi đã hoàn đủ tiền cho khách ngoài hệ thống.
                                Nhập số tiền không có dấu phân cách hàng nghìn.
                            </p>
                            <c:if test="${not empty errors.refundedAmount}">
                                <p class="alert alert-danger" id="refund-error" role="alert"><c:out
                                    value="${errors.refundedAmount}"/></p>
                            </c:if>
                        </div>
                        <button class="btn btn-primary" type="submit">Xác nhận đã hoàn tiền</button>
                    </form>
                </c:when>
                <c:when test="${payment.status == 'REFUNDED'}">
                    <p class="orders-muted">Đã xác nhận hoàn tiền cho lần thanh toán này.</p>
                </c:when>
                <c:otherwise>
                    <p class="orders-muted">Lần thanh toán này không ở trạng thái chờ xác nhận chuyển khoản.</p>
                </c:otherwise>
            </c:choose>
        </div>
    </section>
</t:layout>
