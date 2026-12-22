<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Quản lý loại da" admin="true" activeNav="skin-types">
    <div class="page-toolbar">
        <div>
            <p class="eyebrow">HÀNG HÓA</p>
            <h1>Quản lý loại da</h1>
        </div>
        <a class="btn btn-primary" href="<c:url value='/admin/skin-types/new'/>">+ Thêm loại da</a>
    </div>

    <c:choose>
        <c:when test="${empty skinTypes}">
            <section class="empty-state">
                <h3>Chưa có loại da nào</h3>
                <p class="text-secondary">Thêm các nhóm loại da (Da dầu, Da khô, Da nhạy cảm...) để gắn cho sản phẩm.</p>
                <a class="btn btn-primary" href="<c:url value='/admin/skin-types/new'/>">Thêm loại da</a>
            </section>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Tên loại da</th>
                            <th>Mô tả</th>
                            <th>Thao tác</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="skinType" items="${skinTypes}">
                            <c:url var="editUrl" value="/admin/skin-types/edit">
                                <c:param name="id" value="${skinType.id}"/>
                            </c:url>
                            <tr>
                                <td>#<c:out value="${skinType.id}"/></td>
                                <td><strong><c:out value="${skinType.name}"/></strong></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${not empty skinType.description}">
                                            <c:out value="${skinType.description}"/>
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
                                            action="<c:url value='/admin/skin-types/delete'/>"
                                            data-confirm="Bạn chắc chắn muốn xóa loại da ${fn:escapeXml(skinType.name)}?"
                                            data-submit-once
                                        >
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="id" value="${skinType.id}">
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
