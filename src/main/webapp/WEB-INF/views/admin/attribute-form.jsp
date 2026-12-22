<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="${isEdit ? 'Chỉnh sửa thuộc tính & giá trị' : 'Thêm thuộc tính'}"/>
<c:set var="attrIdValue" value="${not empty attribute ? attribute.id : param.id}"/>
<c:set var="nameValue" value="${param.name != null ? param.name : attribute.name}"/>
<t:layout title="${pageTitle}" admin="true" activeNav="attributes">
    <div class="page-toolbar">
        <div>
            <p class="eyebrow">HÀNG HÓA · THUỘC TÍNH</p>
            <h1><c:out value="${pageTitle}"/></h1>
        </div>
        <a class="btn btn-outline" href="<c:url value='/admin/attributes'/>">&larr; Quay lại danh sách</a>
    </div>

    <c:if test="${not empty errors}">
        <div class="alert alert-danger" role="alert">
            <span>Vui lòng kiểm tra lại các trường thông tin được đánh dấu bên dưới.</span>
        </div>
    </c:if>

    <section class="form-card">
        <form method="post" action="<c:url value='${formAction}'/>" data-submit-once novalidate>
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <c:if test="${isEdit}">
                <input type="hidden" name="id" value="${fn:escapeXml(attrIdValue)}">
            </c:if>

            <div class="form-group">
                <label class="form-label" for="attribute-name">
                    Tên thuộc tính <span class="form-required">*</span>
                </label>
                <input
                    id="attribute-name"
                    type="text"
                    name="name"
                    class="form-control ${not empty errors.name ? 'is-invalid' : ''}"
                    value="${fn:escapeXml(nameValue)}"
                    required
                    minlength="2"
                    maxlength="100"
                    placeholder="Ví dụ: Dung tích, Tông màu, Chỉ số SPF"
                >
                <c:if test="${not empty errors.name}">
                    <small class="form-error"><c:out value="${errors.name}"/></small>
                </c:if>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn btn-primary">
                    <c:out value="${isEdit ? 'Lưu tên thuộc tính' : 'Tạo thuộc tính'}"/>
                </button>
                <a class="btn btn-outline" href="<c:url value='/admin/attributes'/>">Hủy</a>
            </div>
        </form>
    </section>

    <c:if test="${isEdit and not empty attribute}">
        <section class="admin-section">
            <div class="page-toolbar">
                <div>
                    <p class="eyebrow">GIÁ TRỊ CON</p>
                    <h2>Giá trị của thuộc tính "<c:out value="${attribute.name}"/>"</h2>
                </div>
            </div>

            <div class="form-card">
                <form method="post" action="<c:url value='/admin/attributes/values/create'/>" data-submit-once novalidate>
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                    <input type="hidden" name="attributeId" value="${attribute.id}">

                    <div class="form-grid">
                        <div class="form-group span-2">
                            <label class="form-label" for="attribute-value">
                                Thêm giá trị mới <span class="form-required">*</span>
                            </label>
                            <input
                                id="attribute-value"
                                type="text"
                                name="value"
                                class="form-control ${not empty errors.value ? 'is-invalid' : ''}"
                                value="${fn:escapeXml(param.value)}"
                                required
                                maxlength="100"
                                placeholder="Ví dụ: 30ml, 50ml, 01 Đỏ đất..."
                            >
                            <c:if test="${not empty errors.value}">
                                <small class="form-error"><c:out value="${errors.value}"/></small>
                            </c:if>
                        </div>
                    </div>

                    <div class="form-actions">
                        <button type="submit" class="btn btn-primary btn-sm">+ Thêm giá trị</button>
                    </div>
                </form>
            </div>

            <div class="admin-section">
                <c:choose>
                    <c:when test="${empty attribute.values}">
                        <div class="empty-state">
                            <h3>Chưa có giá trị nào</h3>
                            <p class="text-secondary">Thêm ít nhất một giá trị ở ô phía trên để gắn cho các biến thể sản phẩm.</p>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="table-wrap">
                            <table class="data-table responsive-data-table">
                                <thead>
                                    <tr>
                                        <th scope="col">ID</th>
                                        <th scope="col">Giá trị</th>
                                        <th scope="col">Thao tác</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="val" items="${attribute.values}">
                                        <tr>
                                            <td data-label="ID">#<c:out value="${val.id}"/></td>
                                            <td data-label="Giá trị"><strong><c:out value="${val.value}"/></strong></td>
                                            <td data-label="Thao tác">
                                                <form
                                                    method="post"
                                                    action="<c:url value='/admin/attributes/values/delete'/>"
                                                    data-confirm="Bạn chắc chắn muốn xóa giá trị ${fn:escapeXml(val.value)}?"
                                                    data-submit-once
                                                >
                                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                    <input type="hidden" name="id" value="${val.id}">
                                                    <input type="hidden" name="attributeId" value="${attribute.id}">
                                                    <button type="submit" class="btn btn-danger btn-sm">Xóa</button>
                                                </form>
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
    </c:if>
</t:layout>
