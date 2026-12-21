<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Quản lý thương hiệu" admin="true" activeNav="brands">
    <div class="page-toolbar">
        <div>
            <p class="eyebrow">HÀNG HÓA</p>
            <h1>Quản lý thương hiệu</h1>
        </div>
        <a class="btn btn-primary" href="<c:url value='/admin/brands/new'/>">+ Thêm thương hiệu</a>
    </div>

    <c:if test="${not empty errors.id}">
        <p class="alert alert-danger" role="alert"><c:out value="${errors.id}"/></p>
    </c:if>

    <c:choose>
        <c:when test="${empty brands}">
            <section class="empty-state">
                <h3>Chưa có thương hiệu nào</h3>
                <p class="text-secondary">Tạo thương hiệu đầu tiên để gắn cho sản phẩm của LUNEA.</p>
                <a class="btn btn-primary" href="<c:url value='/admin/brands/new'/>">Thêm thương hiệu</a>
            </section>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Thương hiệu</th>
                            <th>Xuất xứ</th>
                            <th>Logo</th>
                            <th>Mô tả</th>
                            <th>Thao tác</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="brand" items="${brands}">
                            <c:url var="editUrl" value="/admin/brands/edit">
                                <c:param name="id" value="${brand.id}"/>
                            </c:url>
                            <tr>
                                <td>#<c:out value="${brand.id}"/></td>
                                <td><strong><c:out value="${brand.name}"/></strong></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${not empty brand.origin}">
                                            <c:out value="${brand.origin}"/>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="caption">—</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${not empty brand.logoUrl}">
                                            <span class="caption"><c:out value="${brand.logoUrl}"/></span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="caption">Chưa có</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${not empty brand.description}">
                                            <c:out value="${brand.description}"/>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="caption">—</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <div class="table-actions">
                                        <a class="btn btn-outline btn-sm" href="${editUrl}">Sửa</a>
                                        <form
                                            method="post"
                                            action="<c:url value='/admin/brands/delete'/>"
                                            data-confirm="Bạn chắc chắn muốn xóa thương hiệu ${fn:escapeXml(brand.name)}?"
                                            data-submit-once
                                        >
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="id" value="${brand.id}">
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
