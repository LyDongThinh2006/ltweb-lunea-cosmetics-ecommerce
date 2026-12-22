<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>

<t:layout title="Sổ địa chỉ" extraCss="/assets/css/account.css">
    <section class="lu-account-shell">
        <%@ include file="/WEB-INF/views/fragments/account-sidebar.jspf" %>

        <div class="lu-account-panel">
            <div class="lu-panel-head">
                <div class="lu-auth-head">
                    <h1>Sổ địa chỉ</h1>
                    <p class="lu-muted">Quản lý địa chỉ nhận hàng và chọn địa chỉ mặc định khi thanh toán.</p>
                </div>
                <a class="lu-btn lu-primary lu-btn-sm" href="<c:url value='/account/addresses/new'/>">+ Thêm địa chỉ</a>
            </div>

            <c:choose>
                <c:when test="${empty addresses}">
                    <div class="lu-empty-box">
                        <p class="lu-muted">Bạn chưa lưu địa chỉ nhận hàng nào.</p>
                        <a class="lu-btn lu-primary lu-btn-sm" href="<c:url value='/account/addresses/new'/>">
                            Thêm địa chỉ đầu tiên
                        </a>
                    </div>
                </c:when>

                <c:otherwise>
                    <div class="lu-address-list">
                        <c:forEach var="addr" items="${addresses}">
                            <article class="lu-address-card ${addr['default'] ? 'is-default' : ''}">
                                <div class="lu-address-info">
                                    <div class="lu-address-title">
                                        <strong><c:out value="${addr.receiverName}"></c:out></strong>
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
                                    </c:url>
                                    <a class="lu-btn lu-btn-outline lu-btn-sm" href="${editUrl}">Sửa</a>

                                    <c:if test="${not addr['default']}">
                                        <form method="post" action="<c:url value='/account/addresses/default'/>">
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="id" value="${addr.id}">
                                            <button class="lu-btn lu-btn-outline lu-btn-sm" type="submit">Đặt mặc định</button>
                                        </form>
                                    </c:if>

                                    <form method="post" action="<c:url value='/account/addresses/delete'/>">
                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="id" value="${addr.id}">
                                        <button class="lu-btn lu-btn-danger-text lu-btn-sm" type="submit">Xóa</button>
                                    </form>
                                </div>
                            </article>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </section>
</t:layout>
