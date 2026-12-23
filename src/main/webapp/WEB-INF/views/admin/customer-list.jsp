<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Quản lý khách hàng" admin="true" activeNav="customers" extraCss="/assets/css/admin-account.css">
    <section class="la-admin">
        <div class="la-panel">
            <div class="la-panel-head">
                <div>
                    <h1>Quản lý khách hàng</h1>
                    <p class="la-muted">Theo dõi danh sách khách hàng và khóa hoặc mở khóa tài khoản khi cần.</p>
                </div>
            </div>

            <c:choose>
                <c:when test="${empty customers}">
                    <div class="la-empty">Chưa có khách hàng nào đăng ký.</div>
                </c:when>
                <c:otherwise>
                    <div class="la-table-wrap">
                        <table class="la-table">
                            <thead>
                            <tr>
                                <th>Khách hàng</th>
                                <th>Số điện thoại</th>
                                <th>Loại da</th>
                                <th>Ngày tạo</th>
                                <th>Trạng thái</th>
                                <th>Thao tác</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="cust" items="${customers}">
                                <tr>
                                    <td data-label="Khách hàng">
                                        <div>
                                            <strong><c:out value="${cust.fullName}"/></strong>
                                            <span class="la-cell-sub"><c:out value="${cust.email}"/></span>
                                        </div>
                                    </td>
                                    <td data-label="Số điện thoại"><c:out value="${cust.phone}"/></td>
                                    <td data-label="Loại da">
                                        <c:out value="${not empty cust.skinTypeName ? cust.skinTypeName : 'Chưa xác định'}"/>
                                    </td>
                                    <td data-label="Ngày tạo"><c:out value="${cust.createdAtText}"/></td>
                                    <td data-label="Trạng thái">
                                        <c:choose>
                                            <c:when test="${cust.active}">
                                                <span class="la-tag la-tag-active">Hoạt động</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="la-tag la-tag-locked">Đã khóa</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td data-label="Thao tác">
                                        <div class="la-actions">
                                            <c:choose>
                                                <c:when test="${cust.active}">
                                                    <form method="post" action="<c:url value='/admin/customers/lock'/>"
                                                          data-submit-once data-confirm="Khóa tài khoản khách hàng này?">
                                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                        <input type="hidden" name="id" value="${cust.id}">
                                                        <button class="la-btn la-btn-danger la-btn-sm" type="submit">Khóa</button>
                                                    </form>
                                                </c:when>
                                                <c:otherwise>
                                                    <form method="post" action="<c:url value='/admin/customers/unlock'/>" data-submit-once>
                                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                        <input type="hidden" name="id" value="${cust.id}">
                                                        <button class="la-btn la-btn-success la-btn-sm" type="submit">Mở khóa</button>
                                                    </form>
                                                </c:otherwise>
                                            </c:choose>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </section>
</t:layout>
