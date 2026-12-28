<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Quản lý nhà cung cấp" admin="true" activeNav="suppliers">
    <div class="page-toolbar">
        <div>
            <p class="eyebrow">KHO HÀNG</p>
            <h1 id="suppliers-title">Quản lý nhà cung cấp</h1>
        </div>
        <a class="btn btn-primary" href="<c:url value='/admin/suppliers/new'/>">+ Thêm nhà cung cấp</a>
    </div>

    <c:if test="${not empty errors.id}">
        <p class="alert alert-danger" role="alert"><c:out value="${errors.id}"/></p>
    </c:if>

    <c:choose>
        <c:when test="${empty suppliers}">
            <section class="empty-state">
                <h2>${pageNumber gt 1 ? 'Trang này không có nhà cung cấp' : 'Chưa có nhà cung cấp nào'}</h2>
                <p class="text-secondary">Thêm nhà cung cấp để tạo phiếu nhập hàng vào kho LUNEA.</p>
                <a class="btn btn-primary" href="<c:url value='/admin/suppliers/new'/>">Thêm nhà cung cấp</a>
            </section>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table class="data-table responsive-data-table" aria-labelledby="suppliers-title">
                    <thead>
                        <tr>
                            <th scope="col">ID</th>
                            <th scope="col">Nhà cung cấp</th>
                            <th scope="col">Điện thoại</th>
                            <th scope="col">Email</th>
                            <th scope="col">Địa chỉ</th>
                            <th scope="col">Thao tác</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="s" items="${suppliers}">
                            <c:url var="editUrl" value="/admin/suppliers/edit">
                                <c:param name="id" value="${s.id}"/>
                            </c:url>
                            <tr>
                                <td data-label="ID">#<c:out value="${s.id}"/></td>
                                <td data-label="Nhà cung cấp"><strong><c:out value="${s.name}"/></strong></td>
                                <td data-label="Điện thoại"><c:out value="${not empty s.phone ? s.phone : '—'}"/></td>
                                <td data-label="Email"><c:out value="${not empty s.email ? s.email : '—'}"/></td>
                                <td data-label="Địa chỉ"><c:out value="${not empty s.address ? s.address : '—'}"/></td>
                                <td data-label="Thao tác">
                                    <div class="table-actions">
                                        <a class="btn btn-outline btn-sm" href="<c:out value='${editUrl}'/>">Sửa</a>
                                        <form method="post" action="<c:url value='/admin/suppliers/delete'/>"
                                              data-confirm="Bạn chắc chắn muốn xóa nhà cung cấp ${fn:escapeXml(s.name)}?"
                                              data-submit-once>
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="id" value="${s.id}">
                                            <button type="submit" class="btn btn-danger btn-sm">Xóa</button>
                                        </form>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
    <t:admin-pagination path="/admin/suppliers"/>
</t:layout>
