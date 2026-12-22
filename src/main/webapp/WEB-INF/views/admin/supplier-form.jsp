<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="${isEdit ? 'Chỉnh sửa nhà cung cấp' : 'Thêm nhà cung cấp'}"/>
<c:set var="supplierIdValue" value="${param.id != null ? param.id : supplier.id}"/>
<c:set var="nameValue" value="${param.name != null ? param.name : supplier.name}"/>
<c:set var="phoneValue" value="${param.phone != null ? param.phone : supplier.phone}"/>
<c:set var="emailValue" value="${param.email != null ? param.email : supplier.email}"/>
<c:set var="addressValue" value="${param.address != null ? param.address : supplier.address}"/>
<t:layout title="${pageTitle}" admin="true" activeNav="suppliers">
    <div class="page-toolbar">
        <div>
            <p class="eyebrow">KHO HÀNG · NHÀ CUNG CẤP</p>
            <h1 id="supplier-form-title"><c:out value="${pageTitle}"/></h1>
        </div>
        <a class="btn btn-outline" href="<c:url value='/admin/suppliers'/>">&larr; Quay lại danh sách</a>
    </div>

    <c:if test="${not empty errors}">
        <div class="alert alert-danger" role="alert">
            <span>Vui lòng kiểm tra lại các trường thông tin được đánh dấu bên dưới.</span>
        </div>
    </c:if>

    <section class="form-card" aria-labelledby="supplier-form-title">
        <form method="post" action="<c:url value='${formAction}'/>" data-submit-once novalidate>
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <c:if test="${isEdit}">
                <input type="hidden" name="id" value="${fn:escapeXml(supplierIdValue)}">
            </c:if>

            <div class="form-grid">
                <div class="form-group span-2">
                    <label class="form-label" for="supplier-name">
                        Tên nhà cung cấp <span class="form-required">*</span>
                    </label>
                    <input id="supplier-name" type="text" name="name" required minlength="2" maxlength="150"
                           class="form-control ${not empty errors.name ? 'is-invalid' : ''}"
                           value="${fn:escapeXml(nameValue)}" placeholder="Ví dụ: Công ty TNHH Mỹ phẩm Á Châu">
                    <c:if test="${not empty errors.name}">
                        <small class="form-error"><c:out value="${errors.name}"/></small>
                    </c:if>
                </div>

                <div class="form-group">
                    <label class="form-label" for="supplier-phone">Số điện thoại</label>
                    <input id="supplier-phone" type="text" name="phone" maxlength="20"
                           class="form-control ${not empty errors.phone ? 'is-invalid' : ''}"
                           value="${fn:escapeXml(phoneValue)}" placeholder="0901234567">
                    <c:if test="${not empty errors.phone}">
                        <small class="form-error"><c:out value="${errors.phone}"/></small>
                    </c:if>
                </div>

                <div class="form-group">
                    <label class="form-label" for="supplier-email">Email</label>
                    <input id="supplier-email" type="email" name="email" maxlength="150"
                           class="form-control ${not empty errors.email ? 'is-invalid' : ''}"
                           value="${fn:escapeXml(emailValue)}" placeholder="contact@supplier.vn">
                    <c:if test="${not empty errors.email}">
                        <small class="form-error"><c:out value="${errors.email}"/></small>
                    </c:if>
                </div>

                <div class="form-group span-2">
                    <label class="form-label" for="supplier-address">Địa chỉ</label>
                    <textarea id="supplier-address" name="address" maxlength="500"
                              class="form-textarea ${not empty errors.address ? 'is-invalid' : ''}"
                              placeholder="Số nhà, đường, quận/huyện, tỉnh/thành..."><c:out value="${addressValue}"/></textarea>
                    <c:if test="${not empty errors.address}">
                        <small class="form-error"><c:out value="${errors.address}"/></small>
                    </c:if>
                </div>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn btn-primary">
                    <c:out value="${isEdit ? 'Lưu thay đổi' : 'Tạo nhà cung cấp'}"/>
                </button>
                <a class="btn btn-outline" href="<c:url value='/admin/suppliers'/>">Hủy</a>
            </div>
        </form>
    </section>
</t:layout>
