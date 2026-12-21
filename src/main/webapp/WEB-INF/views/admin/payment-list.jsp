<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Quản lý thanh toán" admin="true" activeNav="payments" extraCss="/assets/css/orders.css">
    <fmt:setLocale value="vi_VN"/>
    <section class="orders-page admin-orders" aria-labelledby="payments-title">
        <h1 id="payments-title">Quản lý thanh toán</h1>
        <c:choose>
            <c:when test="${empty payments}">
                <p class="order-panel">Không có thanh toán trên trang này.</p>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="data-table admin-order-table" aria-labelledby="payments-title">
                        <thead><tr>
                            <th scope="col">Đơn hàng</th>
                            <th scope="col">Phương thức</th>
                            <th scope="col">Số tiền</th>
                            <th scope="col">Trạng thái</th>
                            <th scope="col">Mã giao dịch</th>
                            <th scope="col">Ngày xác nhận</th>
                            <th scope="col">Thao tác</th>
                        </tr></thead>
                        <tbody>
                            <c:forEach items="${payments}" var="payment">
                                <c:url var="orderUrl" value="/admin/orders/detail">
                                    <c:param name="id" value="${payment.orderId}"/>
                                </c:url>
                                <tr>
                                    <td data-label="Đơn hàng">
                                        <a class="order-admin-link" href="${orderUrl}"><c:out value="${payment.orderCode}"/></a>
                                    </td>
                                    <td data-label="Phương thức"><c:out value="${payment.method.label}"/></td>
                                    <td data-label="Số tiền"><fmt:formatNumber value="${payment.amount}"/> ₫</td>
                                    <td data-label="Trạng thái"><span
                                            class="order-badge status-${payment.awaitingRefund ? 'AWAITING-REFUND' : payment.status}">
                                        <c:out value="${payment.awaitingRefund ? 'Cần hoàn tiền' : payment.status.label}"/>
                                    </span></td>
                                    <td data-label="Mã giao dịch"><c:out value="${payment.transactionCode}" default="—"/></td>
                                    <td data-label="Ngày xác nhận"><c:out value="${payment.paidAtLabel}" default="—"/></td>
                                    <td data-label="Thao tác">
                                        <c:choose>
                                            <c:when test="${payment.confirmableBankTransfer or payment.awaitingRefund}">
                                                <c:url var="confirmUrl" value="/admin/payments/confirm">
                                                    <c:param name="orderId" value="${payment.orderId}"/>
                                                    <c:param name="paymentId" value="${payment.id}"/>
                                                </c:url>
                                                <a class="order-admin-link" href="<c:out value='${confirmUrl}'/>">
                                                    ${payment.awaitingRefund ? 'Xác nhận hoàn tiền' : 'Xử lý'}</a>
                                            </c:when>
                                            <c:otherwise>—</c:otherwise>
                                        </c:choose>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
        <c:if test="${pageNumber gt 1 or hasNext}">
            <nav class="pagination order-admin-pagination" aria-label="Phân trang thanh toán">
                <c:if test="${pageNumber gt 1}">
                    <a class="btn btn-outline" href="<c:url value='/admin/payments'><c:param name='page' value='${pageNumber - 1}'/></c:url>">Trang trước</a>
                </c:if>
                <span aria-current="page">Trang <c:out value="${pageNumber}"/></span>
                <c:if test="${hasNext}">
                    <a class="btn btn-outline" href="<c:url value='/admin/payments'><c:param name='page' value='${pageNumber + 1}'/></c:url>">Trang sau</a>
                </c:if>
            </nav>
        </c:if>
    </section>
</t:layout>
