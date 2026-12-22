<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Quản lý thuộc tính" admin="true" activeNav="attributes">
    <div class="page-toolbar">
        <div>
            <p class="eyebrow">HÀNG HÓA</p>
            <h1>Quản lý thuộc tính &amp; giá trị</h1>
        </div>
        <a class="btn btn-primary" href="<c:url value='/admin/attributes/new'/>">+ Thêm thuộc tính</a>
    </div>

    <c:choose>
        <c:when test="${empty attributes}">
            <section class="empty-state">
                <h3>Chưa có thuộc tính nào</h3>
                <p class="text-secondary">Tạo các thuộc tính phân loại biến thể như Dung tích, Tông màu, Chỉ số SPF...</p>
                <a class="btn btn-primary" href="<c:url value='/admin/attributes/new'/>">Thêm thuộc tính</a>
            </section>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table class="data-table responsive-data-table">
                    <thead>
                        <tr>
                            <th scope="col">ID</th>
                            <th scope="col">Tên thuộc tính</th>
                            <th scope="col">Các giá trị hiện có</th>
                            <th scope="col">Thao tác</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="attr" items="${attributes}">
                            <c:url var="editUrl" value="/admin/attributes/edit">
                                <c:param name="id" value="${attr.id}"/>
                            </c:url>
                            <tr>
                                <td data-label="ID">#<c:out value="${attr.id}"/></td>
                                <td data-label="Tên thuộc tính"><strong><c:out value="${attr.name}"/></strong></td>
                                <td data-label="Các giá trị hiện có">
                                    <c:choose>
                                        <c:when test="${empty attr.values}">
                                            <span class="caption">Chưa có giá trị nào</span>
                                        </c:when>
                                        <c:otherwise>
                                            <div class="chip-list">
                                                <c:forEach var="val" items="${attr.values}">
                                                    <span class="badge"><c:out value="${val.value}"/></span>
                                                </c:forEach>
                                            </div>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td data-label="Thao tác">
                                    <div class="table-actions">
                                        <a class="btn btn-outline btn-sm" href="${editUrl}">Sửa &amp; Giá trị</a>
                                        <form
                                            method="post"
                                            action="<c:url value='/admin/attributes/delete'/>"
                                            data-confirm="Bạn chắc chắn muốn xóa thuộc tính ${fn:escapeXml(attr.name)}?"
                                            data-submit-once
                                        >
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="id" value="${attr.id}">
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
