<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Quản lý danh mục" admin="true" activeNav="categories">
    <div class="page-toolbar">
        <div>
            <p class="eyebrow">HÀNG HÓA</p>
            <h1>Quản lý danh mục</h1>
        </div>
        <a class="btn btn-primary" href="<c:url value='/admin/categories/new'/>">+ Thêm danh mục</a>
    </div>

    <c:choose>
        <c:when test="${empty categories}">
            <section class="empty-state">
                <h3>Chưa có danh mục nào</h3>
                <p class="text-secondary">Tạo danh mục gốc (ví dụ: Chăm sóc da, Trang điểm) và các danh mục con tương ứng.</p>
                <a class="btn btn-primary" href="<c:url value='/admin/categories/new'/>">Thêm danh mục</a>
            </section>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table class="data-table responsive-data-table">
                    <thead>
                        <tr>
                            <th scope="col">ID</th>
                            <th scope="col">Tên danh mục</th>
                            <th scope="col">Slug</th>
                            <th scope="col">Danh mục cha</th>
                            <th scope="col">Mô tả</th>
                            <th scope="col">Thao tác</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="category" items="${categories}">
                            <c:url var="editUrl" value="/admin/categories/edit">
                                <c:param name="id" value="${category.id}"/>
                            </c:url>
                            <tr>
                                <td data-label="ID">#<c:out value="${category.id}"/></td>
                                <td data-label="Tên danh mục"><strong><c:out value="${category.name}"/></strong></td>
                                <td data-label="Slug"><code>/<c:out value="${category.slug}"/></code></td>
                                <td data-label="Danh mục cha">
                                    <c:choose>
                                        <c:when test="${not empty category.parentName}">
                                            <c:out value="${category.parentName}"/>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge">Danh mục gốc</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td data-label="Mô tả">
                                    <c:choose>
                                        <c:when test="${not empty category.description}">
                                            <c:out value="${category.description}"/>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="caption">—</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td data-label="Thao tác">
                                    <div class="table-actions">
                                        <a class="btn btn-outline btn-sm" href="${editUrl}">Sửa</a>
                                        <form
                                            method="post"
                                            action="<c:url value='/admin/categories/delete'/>"
                                            data-confirm="Bạn chắc chắn muốn xóa danh mục ${fn:escapeXml(category.name)}?"
                                            data-submit-once
                                        >
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="id" value="${category.id}">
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
</t:layout>
