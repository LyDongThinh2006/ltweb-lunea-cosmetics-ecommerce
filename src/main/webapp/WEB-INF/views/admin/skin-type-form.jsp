<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="${isEdit ? 'Chỉnh sửa loại da' : 'Thêm loại da'}"/>
<c:set var="skinTypeIdValue" value="${param.id != null ? param.id : skinType.id}"/>
<c:set var="nameValue" value="${param.name != null ? param.name : skinType.name}"/>
<c:set var="descriptionValue" value="${param.description != null ? param.description : skinType.description}"/>
<t:layout title="${pageTitle}" admin="true" activeNav="skin-types">
    <div class="page-toolbar">
        <div>
            <p class="eyebrow">HÀNG HÓA · LOẠI DA</p>
            <h1><c:out value="${pageTitle}"/></h1>
        </div>
        <a class="btn btn-outline" href="<c:url value='/admin/skin-types'/>">&larr; Quay lại danh sách</a>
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
                <input type="hidden" name="id" value="${fn:escapeXml(skinTypeIdValue)}">
            </c:if>

            <div class="form-grid">
                <div class="form-group span-2">
                    <label class="form-label" for="skin-type-name">
                        Tên loại da <span class="form-required">*</span>
                    </label>
                    <input
                        id="skin-type-name"
                        type="text"
                        name="name"
                        class="form-control ${not empty errors.name ? 'is-invalid' : ''}"
                        value="${fn:escapeXml(nameValue)}"
                        required
                        minlength="2"
                        maxlength="100"
                        placeholder="Ví dụ: Da dầu, Da khô, Da hỗn hợp, Da nhạy cảm"
                    >
                    <c:if test="${not empty errors.name}">
                        <small class="form-error"><c:out value="${errors.name}"/></small>
                    </c:if>
                </div>

                <div class="form-group span-2">
                    <label class="form-label" for="skin-type-description">Mô tả đặc điểm</label>
                    <textarea
                        id="skin-type-description"
                        name="description"
                        class="form-textarea ${not empty errors.description ? 'is-invalid' : ''}"
                        maxlength="500"
                        placeholder="Đặc điểm nhận biết và gợi ý chăm sóc cho loại da này..."
                    ><c:out value="${descriptionValue}"/></textarea>
                    <c:if test="${not empty errors.description}">
                        <small class="form-error"><c:out value="${errors.description}"/></small>
                    </c:if>
                </div>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn btn-primary">
                    <c:out value="${isEdit ? 'Lưu thay đổi' : 'Tạo loại da'}"/>
                </button>
                <a class="btn btn-outline" href="<c:url value='/admin/skin-types'/>">Hủy</a>
            </div>
        </form>
    </section>
</t:layout>
