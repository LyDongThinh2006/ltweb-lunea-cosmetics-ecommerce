<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="${isEdit ? 'Chỉnh sửa danh mục' : 'Thêm danh mục'}"/>
<c:set var="categoryIdValue" value="${param.id != null ? param.id : category.id}"/>
<c:set var="nameValue" value="${param.name != null ? param.name : category.name}"/>
<c:set var="slugValue" value="${param.slug != null ? param.slug : category.slug}"/>
<c:set var="parentIdValue" value="${param.parentId != null ? param.parentId : category.parentId}"/>
<c:set var="descriptionValue" value="${param.description != null ? param.description : category.description}"/>
<t:layout title="${pageTitle}" admin="true" activeNav="categories">
    <div class="page-toolbar">
        <div>
            <p class="eyebrow">HÀNG HÓA · DANH MỤC</p>
            <h1><c:out value="${pageTitle}"/></h1>
        </div>
        <a class="btn btn-outline" href="<c:url value='/admin/categories'/>">&larr; Quay lại danh sách</a>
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
                <input type="hidden" name="id" value="${fn:escapeXml(categoryIdValue)}">
            </c:if>

            <div class="form-grid">
                <div class="form-group">
                    <label class="form-label" for="category-name">
                        Tên danh mục <span class="form-required">*</span>
                    </label>
                    <input
                        id="category-name"
                        type="text"
                        name="name"
                        class="form-control ${not empty errors.name ? 'is-invalid' : ''}"
                        value="${fn:escapeXml(nameValue)}"
                        required
                        minlength="2"
                        maxlength="100"
                        placeholder="Ví dụ: Chăm sóc da, Serum &amp; Tinh chất"
                    >
                    <c:if test="${not empty errors.name}">
                        <small class="form-error"><c:out value="${errors.name}"/></small>
                    </c:if>
                </div>

                <div class="form-group">
                    <label class="form-label" for="category-slug">
                        Slug URL <span class="form-required">*</span>
                    </label>
                    <input
                        id="category-slug"
                        type="text"
                        name="slug"
                        class="form-control ${not empty errors.slug ? 'is-invalid' : ''}"
                        value="${fn:escapeXml(slugValue)}"
                        required
                        maxlength="120"
                        placeholder="cham-soc-da"
                    >
                    <small class="form-hint">Chỉ gồm chữ thường không dấu, số và dấu gạch ngang (-).</small>
                    <c:if test="${not empty errors.slug}">
                        <small class="form-error"><c:out value="${errors.slug}"/></small>
                    </c:if>
                </div>

                <div class="form-group span-2">
                    <label class="form-label" for="category-parent">Danh mục cha</label>
                    <select
                        id="category-parent"
                        name="parentId"
                        class="form-select ${not empty errors.parentId ? 'is-invalid' : ''}"
                    >
                        <option value="">-- Không có (Danh mục gốc) --</option>
                        <c:forEach var="option" items="${parentOptions}">
                            <c:if test="${empty categoryIdValue or option.id != categoryIdValue}">
                                <option value="${option.id}" ${parentIdValue == option.id ? 'selected' : ''}>
                                    <c:out value="${option.displayName}"/>
                                </option>
                            </c:if>
                        </c:forEach>
                    </select>
                    <small class="form-hint">Không thể chọn chính danh mục này hoặc danh mục con cháu của nó làm cha.</small>
                    <c:if test="${not empty errors.parentId}">
                        <small class="form-error"><c:out value="${errors.parentId}"/></small>
                    </c:if>
                </div>

                <div class="form-group span-2">
                    <label class="form-label" for="category-description">Mô tả danh mục</label>
                    <textarea
                        id="category-description"
                        name="description"
                        class="form-textarea ${not empty errors.description ? 'is-invalid' : ''}"
                        maxlength="1000"
                        placeholder="Giới thiệu ngắn về nhóm sản phẩm trong danh mục này..."
                    ><c:out value="${descriptionValue}"/></textarea>
                    <c:if test="${not empty errors.description}">
                        <small class="form-error"><c:out value="${errors.description}"/></small>
                    </c:if>
                </div>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn btn-primary">
                    <c:out value="${isEdit ? 'Lưu thay đổi' : 'Tạo danh mục'}"/>
                </button>
                <a class="btn btn-outline" href="<c:url value='/admin/categories'/>">Hủy</a>
            </div>
        </form>
    </section>
</t:layout>
