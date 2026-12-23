<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Quản lý nhân viên" admin="true" activeNav="employees" extraCss="/assets/css/admin-account.css">
    <section class="la-admin">
        <div class="la-panel">
            <div class="la-panel-head">
                <div>
                    <h1>Quản lý nhân viên</h1>
                    <p class="la-muted">Tạo tài khoản, phân công vai trò cố định và quản lý trạng thái hoạt động.</p>
                </div>
                <a class="la-btn la-btn-primary" href="<c:url value='/admin/employees/new'/>">+ Thêm nhân viên</a>
            </div>

            <c:choose>
                <c:when test="${empty employees}">
                    <div class="la-empty">Chưa có nhân viên nào trong hệ thống.</div>
                </c:when>
                <c:otherwise>
                    <div class="la-table-wrap">
                        <table class="la-table">
                            <thead>
                            <tr>
                                <th>Nhân viên</th>
                                <th>Số điện thoại</th>
                                <th>Ngày vào làm</th>
                                <th>Vai trò</th>
                                <th>Trạng thái</th>
                                <th>Thao tác</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="emp" items="${employees}">
                                <tr>
                                    <td data-label="Nhân viên">
                                        <div>
                                            <strong><c:out value="${emp.fullName}"/></strong>
                                            <span class="la-cell-sub"><c:out value="${emp.email}"/></span>
                                        </div>
                                    </td>
                                    <td data-label="Số điện thoại"><c:out value="${emp.phone}"/></td>
                                    <td data-label="Ngày vào làm"><c:out value="${emp.hireDateDisplay}"/></td>
                                    <td data-label="Vai trò">
                                        <span class="la-tag la-tag-role"><c:out value="${emp.roleName}"/></span>
                                    </td>
                                    <td data-label="Trạng thái">
                                        <c:choose>
                                            <c:when test="${emp.active}">
                                                <span class="la-tag la-tag-active">Hoạt động</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="la-tag la-tag-locked">Đã khóa</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td data-label="Thao tác">
                                        <div class="la-actions">
                                            <c:url var="editUrl" value="/admin/employees/edit">
                                                <c:param name="id" value="${emp.id}"/>
                                            </c:url>
                                            <a class="la-btn la-btn-outline la-btn-sm" href="${editUrl}">Sửa</a>

                                            <c:choose>
                                                <c:when test="${emp.active}">
                                                    <form method="post" action="<c:url value='/admin/employees/lock'/>"
                                                          data-submit-once data-confirm="Khóa tài khoản nhân viên này?">
                                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                        <input type="hidden" name="id" value="${emp.id}">
                                                        <button class="la-btn la-btn-danger la-btn-sm" type="submit">Khóa</button>
                                                    </form>
                                                </c:when>
                                                <c:otherwise>
                                                    <form method="post" action="<c:url value='/admin/employees/unlock'/>" data-submit-once>
                                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                        <input type="hidden" name="id" value="${emp.id}">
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
