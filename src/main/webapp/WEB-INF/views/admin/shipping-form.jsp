<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="${isEdit ? 'Chỉnh sửa phương thức vận chuyển' : 'Thêm phương thức vận chuyển'}"/>
<c:set var="idValue" value="${param.id != null ? param.id : shippingMethod.id}"/>
<c:set var="nameValue" value="${param.name != null ? param.name : shippingMethod.name}"/>
<c:set var="feeValue" value="${param.baseFee != null ? param.baseFee : shippingMethod.baseFee}"/>
<c:set var="daysValue" value="${param.estimatedDays != null ? param.estimatedDays : shippingMethod.estimatedDays}"/>
<c:set var="activeChecked" value="${param.name != null ? (param.active == 'true' || param.active == 'on') : (isEdit ? shippingMethod.active : true)}"/>
<t:layout title="${pageTitle}" admin="true" activeNav="shipping">
    <div class="page-toolbar">
        <div>
            <p class="eyebrow">CẤU HÌNH BÁN HÀNG · VẬN CHUYỂN</p>
            <h1 id="shipping-form-title"><c:out value="${pageTitle}"/></h1>
        </div>
        <a class="btn btn-outline" href="<c:url value='/admin/shipping'/>">&larr; Quay lại danh sách</a>
    </div>

    <c:if test="${isEdit and shippingMethod.referenced}">
        <div class="alert alert-warning" role="status">
            Phương thức này đã được đơn hàng tham chiếu. Bạn chỉ có thể bật/tắt; muốn đổi tên hoặc phí vui lòng tắt bản này và tạo bản mới.
        </div>
    </c:if>

    <section class="form-card" aria-labelledby="shipping-form-title">
        <form method="post" action="<c:url value='${formAction}'/>" data-submit-once novalidate>
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <c:if test="${isEdit}">
                <input type="hidden" name="id" value="${fn:escapeXml(idValue)}">
            </c:if>

            <div class="form-grid">
                <div class="form-group span-2">
                    <label class="form-label" for="ship-name">
                        Tên phương thức <span class="form-required">*</span>
                    </label>
                    <input id="ship-name" type="text" name="name" required minlength="2" maxlength="100"
                           class="form-control ${not empty errors.name ? 'is-invalid' : ''}"
                           value="${fn:escapeXml(nameValue)}"
                           ${isEdit and shippingMethod.referenced ? 'readonly' : ''}
                           placeholder="Ví dụ: Giao hàng hỏa tốc nội thành">
                    <c:if test="${not empty errors.name}">
                        <small class="form-error"><c:out value="${errors.name}"/></small>
                    </c:if>
                </div>

                <div class="form-group">
                    <label class="form-label" for="ship-fee">
                        Phí cơ bản (VNĐ) <span class="form-required">*</span>
                    </label>
                    <input id="ship-fee" type="number" name="baseFee" min="0" step="1000" required
                           class="form-control ${not empty errors.baseFee ? 'is-invalid' : ''}"
                           value="${fn:escapeXml(feeValue)}"
                           ${isEdit and shippingMethod.referenced ? 'readonly' : ''}
                           placeholder="30000">
                    <c:if test="${not empty errors.baseFee}">
                        <small class="form-error"><c:out value="${errors.baseFee}"/></small>
                    </c:if>
                </div>

                <div class="form-group">
                    <label class="form-label" for="ship-days">
                        Số ngày giao dự kiến <span class="form-required">*</span>
                    </label>
                    <input id="ship-days" type="number" name="estimatedDays" min="1" required
                           class="form-control ${not empty errors.estimatedDays ? 'is-invalid' : ''}"
                           value="${fn:escapeXml(daysValue)}"
                           ${isEdit and shippingMethod.referenced ? 'readonly' : ''}
                           placeholder="3">
                    <c:if test="${not empty errors.estimatedDays}">
                        <small class="form-error"><c:out value="${errors.estimatedDays}"/></small>
                    </c:if>
                </div>

                <div class="form-group span-2">
                    <label class="form-label">
                        <input type="checkbox" name="active" value="true" ${activeChecked ? 'checked' : ''}>
                        Đang hoạt động (cho phép khách chọn khi thanh toán)
                    </label>
                </div>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn btn-primary">
                    <c:out value="${isEdit ? 'Lưu thay đổi' : 'Tạo phương thức'}"/>
                </button>
                <a class="btn btn-outline" href="<c:url value='/admin/shipping'/>">Hủy</a>
            </div>
        </form>
    </section>
</t:layout>
