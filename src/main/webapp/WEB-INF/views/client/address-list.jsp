<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="fromCheckout" value="${param.from eq 'checkout'}"/>
<c:url var="newAddressUrl" value="/account/addresses/new">
    <c:if test="${fromCheckout}"><c:param name="from" value="checkout"/></c:if>
    <c:if test="${not empty checkoutDraftId}"><c:param name="draft" value="${checkoutDraftId}"/></c:if>
</c:url>

<t:layout title="Sổ địa chỉ" extraCss="/assets/css/account.css">
    <section class="lu-account-shell">
        <%@ include file="/WEB-INF/views/fragments/account-sidebar.jspf" %>

        <div class="lu-account-panel">
            <c:if test="${fromCheckout}">
                <c:url var="checkoutUrl" value="/account/checkout">
                    <c:if test="${not empty checkoutDraftId}"><c:param name="draft" value="${checkoutDraftId}"/></c:if>
                </c:url>
                <a class="lu-link" href="<c:out value='${checkoutUrl}'/>">&larr; Quay lại thanh toán</a>
            </c:if>
            <div class="lu-panel-head">
                <div class="lu-auth-head">
                    <h1>Sổ địa chỉ</h1>
                    <p class="lu-muted">Quản lý địa chỉ nhận hàng và chọn địa chỉ mặc định khi thanh toán.</p>
                </div>
                <a class="lu-btn lu-primary lu-btn-sm" href="<c:out value='${newAddressUrl}'/>">+ Thêm địa chỉ</a>
            </div>

            <c:choose>
                <c:when test="${empty addresses}">
                    <div class="lu-empty-box">
                        <p class="lu-muted">Bạn chưa lưu địa chỉ nhận hàng nào.</p>
                        <a class="lu-btn lu-primary lu-btn-sm" href="<c:out value='${newAddressUrl}'/>">
                            Thêm địa chỉ đầu tiên
                        </a>
                    </div>
                </c:when>

                <c:otherwise>
                    <ul class="lu-address-list" role="list">
                        <c:forEach var="addr" items="${addresses}">
                            <li class="lu-address-card ${addr['default'] ? 'is-default' : ''}">
                                <div class="lu-address-info">
                                    <div class="lu-address-title">
                                        <strong id="receiver-${addr.id}"><c:out value="${addr.receiverName}"/></strong>
                                        <span class="lu-muted">· <c:out value="${addr.receiverPhone}"/></span>

                                        <c:if test="${addr['default']}">
                                            <span class="lu-badge">Mặc định</span>
                                        </c:if>
                                    </div>

                                    <p class="lu-muted"><c:out value="${addr.fullAddress}"/></p>
                                </div>

                                <div class="lu-address-actions">
                                    <c:url var="editUrl" value="/account/addresses/edit">
                                        <c:param name="id" value="${addr.id}"/>
                                        <c:if test="${fromCheckout}"><c:param name="from" value="checkout"/></c:if>
                                        <c:if test="${not empty checkoutDraftId}"><c:param name="draft" value="${checkoutDraftId}"/></c:if>
                                    </c:url>
                                    <a class="lu-btn lu-btn-outline lu-btn-sm" href="<c:out value='${editUrl}'/>"
                                       aria-describedby="receiver-${addr.id}">Sửa</a>

                                    <c:if test="${not addr['default']}">
                                        <form method="post" action="<c:url value='/account/addresses/default'/>" data-submit-once>
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="id" value="${addr.id}">
                                            <c:if test="${fromCheckout}"><input type="hidden" name="from" value="checkout"></c:if>
                                            <c:if test="${not empty checkoutDraftId}"><input type="hidden" name="draft" value="${checkoutDraftId}"></c:if>
                                            <button class="lu-btn lu-btn-outline lu-btn-sm" type="submit"
                                                    aria-describedby="receiver-${addr.id}">Đặt mặc định</button>
                                        </form>
                                    </c:if>

                                    <form method="post" action="<c:url value='/account/addresses/delete'/>"
                                          data-submit-once data-confirm="Xóa địa chỉ này khỏi sổ địa chỉ?">
                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="id" value="${addr.id}">
                                        <c:if test="${fromCheckout}"><input type="hidden" name="from" value="checkout"></c:if>
                                        <c:if test="${not empty checkoutDraftId}"><input type="hidden" name="draft" value="${checkoutDraftId}"></c:if>
                                        <button class="lu-btn lu-btn-danger-text lu-btn-sm" type="submit"
                                                aria-describedby="receiver-${addr.id}">Xóa</button>
                                    </form>
                                </div>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>
        </div>
    </section>
</t:layout>
