<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="${isEdit ? 'Chỉnh sửa thương hiệu' : 'Thêm thương hiệu'}"/>
<c:set var="brandIdValue" value="${param.id != null ? param.id : brand.id}"/>
<c:set var="nameValue" value="${param.name != null ? param.name : brand.name}"/>
<c:set var="originValue" value="${param.origin != null ? param.origin : brand.origin}"/>
<c:set var="logoUrlValue" value="${param.logoUrl != null ? param.logoUrl : brand.logoUrl}"/>
<c:set var="descriptionValue" value="${param.description != null ? param.description : brand.description}"/>
<t:layout title="${pageTitle}" admin="true" activeNav="brands">
    <div class="page-toolbar">
        <div>
            <p class="eyebrow">HÀNG HÓA · THƯƠNG HIỆU</p>
            <h1><c:out value="${pageTitle}"/></h1>
        </div>
        <a class="btn btn-outline" href="<c:url value='/admin/brands'/>">&larr; Quay lại danh sách</a>
    </div>

    <c:if test="${not empty errors}">
        <div class="alert alert-danger" role="alert">
            <span>Vui lòng kiểm tra lại các trường thông tin được đánh dấu bên dưới.</span>
            <c:if test="${not empty errors.id}"><span><c:out value="${errors.id}"/></span></c:if>
        </div>
    </c:if>

    <section class="form-card">
        <form method="post" action="<c:url value='${formAction}'/>" data-submit-once novalidate>
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <c:if test="${isEdit}">
                <input type="hidden" name="id" value="${fn:escapeXml(brandIdValue)}">
            </c:if>

            <div class="form-grid">
                <div class="form-group">
                    <label class="form-label" for="brand-name">
                        Tên thương hiệu <span class="form-required">*</span>
                    </label>
                    <input
                        id="brand-name"
                        type="text"
                        name="name"
                        class="form-control ${not empty errors.name ? 'is-invalid' : ''}"
                        value="${fn:escapeXml(nameValue)}"
                        required
                        minlength="2"
                        maxlength="100"
                        placeholder="Ví dụ: La Roche-Posay"
                    >
                    <c:if test="${not empty errors.name}">
                        <small class="form-error"><c:out value="${errors.name}"/></small>
                    </c:if>
                </div>

                <div class="form-group">
                    <label class="form-label" for="brand-origin">Xuất xứ</label>
                    <input
                        id="brand-origin"
                        type="text"
                        name="origin"
                        class="form-control ${not empty errors.origin ? 'is-invalid' : ''}"
                        value="${fn:escapeXml(originValue)}"
                        maxlength="100"
                        placeholder="Ví dụ: Pháp, Hàn Quốc, Việt Nam"
                    >
                    <c:if test="${not empty errors.origin}">
                        <small class="form-error"><c:out value="${errors.origin}"/></small>
                    </c:if>
                </div>

                <div class="form-group span-2">
                    <label class="form-label" for="brand-logo-url">Đường dẫn logo cục bộ</label>
                    <input
                        id="brand-logo-url"
                        type="text"
                        name="logoUrl"
                        class="form-control ${not empty errors.logoUrl ? 'is-invalid' : ''}"
                        value="${fn:escapeXml(logoUrlValue)}"
                        maxlength="255"
                        placeholder="/assets/images/brands/la-roche-posay.png"
                    >
                    <small class="form-hint">Tùy chọn. Nếu nhập, đường dẫn phải bắt đầu bằng /assets/images/ hoặc /media/.</small>
                    <c:if test="${not empty errors.logoUrl}">
                        <small class="form-error"><c:out value="${errors.logoUrl}"/></small>
                    </c:if>
                </div>

                <div class="form-group span-2">
                    <label class="form-label" for="brand-description">Mô tả thương hiệu</label>
                    <textarea
                        id="brand-description"
                        name="description"
                        class="form-textarea ${not empty errors.description ? 'is-invalid' : ''}"
                        maxlength="1000"
                        placeholder="Giới thiệu ngắn về thương hiệu và dòng sản phẩm nổi bật..."
                    ><c:out value="${descriptionValue}"/></textarea>
                    <c:if test="${not empty errors.description}">
                        <small class="form-error"><c:out value="${errors.description}"/></small>
                    </c:if>
                </div>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn btn-primary">
                    <c:out value="${isEdit ? 'Lưu thay đổi' : 'Tạo thương hiệu'}"/>
                </button>
                <a class="btn btn-outline" href="<c:url value='/admin/brands'/>">Hủy</a>
            </div>
        </form>
    </section>
</t:layout>
