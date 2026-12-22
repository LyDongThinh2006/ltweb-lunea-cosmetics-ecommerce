<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="${isEdit ? 'Chỉnh sửa mã giảm giá' : 'Tạo mã giảm giá'}"/>
<c:set var="idValue" value="${param.id != null ? param.id : coupon.id}"/>
<c:set var="versionValue" value="${param.version != null ? param.version : coupon.version}"/>
<c:set var="codeValue" value="${param.code != null ? param.code : coupon.code}"/>
<c:set var="typeValue" value="${param.discountType != null ? param.discountType : coupon.discountType}"/>
<c:set var="valueValue" value="${param.discountValue != null ? param.discountValue : coupon.discountValue}"/>
<c:set var="minValue" value="${param.minOrderValue != null ? param.minOrderValue : (isEdit ? coupon.minOrderValue : 0)}"/>
<c:set var="startValue" value="${param.startDate != null ? param.startDate : coupon.startDateInput}"/>
<c:set var="endValue" value="${param.endDate != null ? param.endDate : coupon.endDateInput}"/>
<c:set var="limitValue" value="${param.usageLimit != null ? param.usageLimit : coupon.usageLimit}"/>
<c:set var="activeChecked" value="${param.code != null ? (param.active == 'true' || param.active == 'on') : (isEdit ? coupon.active : true)}"/>
<t:layout title="${pageTitle}" admin="true" activeNav="coupons">
    <div class="page-toolbar">
        <div>
            <p class="eyebrow">CẤU HÌNH BÁN HÀNG · COUPON</p>
            <h1 id="coupon-form-title"><c:out value="${pageTitle}"/></h1>
        </div>
        <a class="btn btn-outline" href="<c:url value='/admin/coupons'/>">&larr; Quay lại danh sách</a>
    </div>

    <c:if test="${isEdit and coupon.referenced}">
        <div class="alert alert-warning" role="status">
            Mã này đã được đơn hàng tham chiếu (đã dùng ${coupon.usedCount} lượt). Bạn chỉ có thể bật/tắt hoặc điều chỉnh giới hạn lượt sử dụng (&ge; ${coupon.usedCount}).
        </div>
    </c:if>

    <c:if test="${not empty errors}">
        <div class="alert alert-danger" role="alert">
            <span>Vui lòng kiểm tra lại các trường thông tin được đánh dấu bên dưới.</span>
        </div>
    </c:if>

    <section class="form-card" aria-labelledby="coupon-form-title">
        <form method="post" action="<c:url value='${formAction}'/>" data-submit-once novalidate>
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <c:if test="${isEdit}">
                <input type="hidden" name="id" value="${fn:escapeXml(idValue)}">
                <input type="hidden" name="version" value="${fn:escapeXml(versionValue)}">
            </c:if>

            <div class="form-grid">
                <div class="form-group">
                    <label class="form-label" for="coupon-code">
                        Mã giảm giá <span class="form-required">*</span>
                    </label>
                    <input id="coupon-code" type="text" name="code" required minlength="4" maxlength="30"
                           class="form-control ${not empty errors.code ? 'is-invalid' : ''}"
                           value="${fn:escapeXml(codeValue)}"
                           ${isEdit and coupon.referenced ? 'readonly' : ''}
                           placeholder="LUNEA10">
                    <c:if test="${not empty errors.code}">
                        <small class="form-error"><c:out value="${errors.code}"/></small>
                    </c:if>
                </div>

                <div class="form-group">
                    <label class="form-label" for="coupon-type">
                        Loại giảm giá <span class="form-required">*</span>
                    </label>
                    <c:choose>
                        <c:when test="${isEdit and coupon.referenced}">
                            <input type="hidden" name="discountType" value="${fn:escapeXml(typeValue)}">
                            <input id="coupon-type" type="text" class="form-control" value="${fn:escapeXml(typeValue)}" readonly>
                        </c:when>
                        <c:otherwise>
                            <select id="coupon-type" name="discountType" class="form-control ${not empty errors.discountType ? 'is-invalid' : ''}" required>
                                <c:forEach var="t" items="${discountTypes}">
                                    <option value="${t}" ${typeValue == t ? 'selected' : ''}>
                                        <c:out value="${t == 'PERCENTAGE' ? 'Phần trăm (%)' : 'Số tiền cố định (đ)'}"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </c:otherwise>
                    </c:choose>
                    <c:if test="${not empty errors.discountType}">
                        <small class="form-error"><c:out value="${errors.discountType}"/></small>
                    </c:if>
                </div>

                <div class="form-group">
                    <label class="form-label" for="coupon-value">
                        Giá trị giảm <span class="form-required">*</span>
                    </label>
                    <input id="coupon-value" type="number" name="discountValue" step="0.01" min="0.01" required
                           class="form-control ${not empty errors.discountValue ? 'is-invalid' : ''}"
                           value="${fn:escapeXml(valueValue)}"
                           ${isEdit and coupon.referenced ? 'readonly' : ''}
                           placeholder="10 hoặc 30000">
                    <c:if test="${not empty errors.discountValue}">
                        <small class="form-error"><c:out value="${errors.discountValue}"/></small>
                    </c:if>
                </div>

                <div class="form-group">
                    <label class="form-label" for="coupon-min">
                        Đơn tối thiểu (VNĐ) <span class="form-required">*</span>
                    </label>
                    <input id="coupon-min" type="number" name="minOrderValue" step="1000" min="0" required
                           class="form-control ${not empty errors.minOrderValue ? 'is-invalid' : ''}"
                           value="${fn:escapeXml(minValue)}"
                           ${isEdit and coupon.referenced ? 'readonly' : ''}
                           placeholder="200000">
                    <c:if test="${not empty errors.minOrderValue}">
                        <small class="form-error"><c:out value="${errors.minOrderValue}"/></small>
                    </c:if>
                </div>

                <div class="form-group">
                    <label class="form-label" for="coupon-start">
                        Bắt đầu <span class="form-required">*</span>
                    </label>
                    <input id="coupon-start" type="datetime-local" name="startDate" required
                           class="form-control ${not empty errors.startDate ? 'is-invalid' : ''}"
                           value="${fn:escapeXml(startValue)}"
                           ${isEdit and coupon.referenced ? 'readonly' : ''}>
                    <c:if test="${not empty errors.startDate}">
                        <small class="form-error"><c:out value="${errors.startDate}"/></small>
                    </c:if>
                </div>

                <div class="form-group">
                    <label class="form-label" for="coupon-end">
                        Kết thúc <span class="form-required">*</span>
                    </label>
                    <input id="coupon-end" type="datetime-local" name="endDate" required
                           class="form-control ${not empty errors.endDate ? 'is-invalid' : ''}"
                           value="${fn:escapeXml(endValue)}"
                           ${isEdit and coupon.referenced ? 'readonly' : ''}>
                    <c:if test="${not empty errors.endDate}">
                        <small class="form-error"><c:out value="${errors.endDate}"/></small>
                    </c:if>
                </div>

                <div class="form-group">
                    <label class="form-label" for="coupon-limit">Giới hạn lượt sử dụng (để trống nếu không giới hạn)</label>
                    <input id="coupon-limit" type="number" name="usageLimit" min="1"
                           class="form-control ${not empty errors.usageLimit ? 'is-invalid' : ''}"
                           value="${fn:escapeXml(limitValue)}" placeholder="100">
                    <c:if test="${not empty errors.usageLimit}">
                        <small class="form-error"><c:out value="${errors.usageLimit}"/></small>
                    </c:if>
                </div>

                <div class="form-group">
                    <label class="form-label">Trạng thái</label>
                    <label>
                        <input type="checkbox" name="active" value="true" ${activeChecked ? 'checked' : ''}>
                        Đang hoạt động
                    </label>
                </div>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn btn-primary">
                    <c:out value="${isEdit ? 'Lưu thay đổi' : 'Tạo mã giảm giá'}"/>
                </button>
                <a class="btn btn-outline" href="<c:url value='/admin/coupons'/>">Hủy</a>
            </div>
        </form>
    </section>
</t:layout>
