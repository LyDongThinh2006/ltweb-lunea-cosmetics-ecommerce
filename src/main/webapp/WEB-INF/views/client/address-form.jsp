<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="isEdit" value="${not empty address}"/>
<c:set var="fromCheckout" value="${param.from eq 'checkout'}"/>
<c:url var="backUrl" value="${fromCheckout ? '/account/checkout' : '/account/addresses'}">
    <c:if test="${not empty checkoutDraftId}"><c:param name="draft" value="${checkoutDraftId}"/></c:if>
</c:url>
<t:layout title="${isEdit ? 'Sửa địa chỉ' : 'Thêm địa chỉ mới'}"
          extraCss="/assets/css/account.css"
          extraJs="/assets/js/address-regions.js">
    <section class="lu-account-shell">
        <%@ include file="/WEB-INF/views/fragments/account-sidebar.jspf" %>

        <div class="lu-account-panel">
            <a class="lu-link" href="<c:out value='${backUrl}'/>">&larr; ${fromCheckout ? 'Quay lại thanh toán' : 'Quay lại sổ địa chỉ'}</a>

            <div class="lu-auth-head">
                <h1><c:out value="${isEdit ? 'Chỉnh sửa địa chỉ' : 'Thêm địa chỉ mới'}"/></h1>
                <p class="lu-muted">Chọn đầy đủ Tỉnh/Thành phố, Xã/Phường và số nhà, tên đường.</p>
            </div>

            <%-- Giữ lại dữ liệu user vừa nhập (param.*) khi submit lỗi validate hoặc bấm Tải xã/phường;
            ngược lại lấy dữ liệu sẵn có từ address.* (chế độ sửa) hoặc để trống (chế độ thêm mới) --%>
            <c:set var="submitted" value="${not empty errors or param.action eq 'loadWards'}"/>
            <c:set var="valReceiverName" value="${submitted ? param.receiverName : address.receiverName}"/>
            <c:set var="valReceiverPhone" value="${submitted ? param.receiverPhone : address.receiverPhone}"/>
            <c:set var="valProvinceId" value="${submitted ? param.provinceId : address.provinceId}"/>
            <c:set var="valWardId" value="${submitted ? param.wardId : address.wardId}"/>
            <c:set var="valStreet" value="${submitted ? param.street : address.street}"/>
            <c:set var="valDefault" value="${submitted ? (param.isDefault == 'true') : (isEdit ? address['default'] : false)}"/>

            <c:url var="formAction" value="${isEdit ? '/account/addresses/update' : '/account/addresses/create'}"/>

            <form class="lu-account-form" method="post" action="<c:out value='${formAction}'/>" data-submit-once>
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <c:if test="${fromCheckout}">
                    <input type="hidden" name="from" value="checkout">
                    <c:if test="${not empty checkoutDraftId}">
                        <input type="hidden" name="draft" value="${checkoutDraftId}">
                    </c:if>
                </c:if>
                <c:if test="${isEdit}">
                    <input type="hidden" name="id" value="${address.id}">
                </c:if>

                <div class="lu-form-row">
                    <div class="lu-field">
                        <label for="addr-name">Tên người nhận</label>
                        <div class="lu-inputwrap ${not empty errors.receiverName ? 'lu-invalid' : ''}">
                            <input id="addr-name" type="text" autocomplete="shipping name" name="receiverName" minlength="2" maxlength="100"
                                   value="${fn:escapeXml(valReceiverName)}" required
                                  aria-invalid="${not empty errors.receiverName}"
                                  ${not empty errors.receiverName ? 'aria-describedby="addr-name-error"' : ''}>
                        </div>
                        <c:if test="${not empty errors.receiverName}">
                            <span class="lu-error-text" id="addr-name-error"><c:out value="${errors.receiverName}"/></span>
                        </c:if>
                    </div>

                    <div class="lu-field">
                        <label for="addr-phone">Số điện thoại nhận hàng</label>
                        <div class="lu-inputwrap ${not empty errors.receiverPhone ? 'lu-invalid' : ''}">
                            <input id="addr-phone" type="tel" autocomplete="shipping tel" name="receiverPhone" placeholder="0901234567"
                                   value="${fn:escapeXml(valReceiverPhone)}" required
                                  aria-invalid="${not empty errors.receiverPhone}"
                                  ${not empty errors.receiverPhone ? 'aria-describedby="addr-phone-error"' : ''}>
                        </div>
                        <c:if test="${not empty errors.receiverPhone}">
                            <span class="lu-error-text" id="addr-phone-error"><c:out value="${errors.receiverPhone}"/></span>
                        </c:if>
                    </div>
                </div>

                <div class="lu-form-row">
                    <div class="lu-field">
                        <label for="addr-province">Tỉnh / Thành phố</label>
                        <div class="lu-inputwrap ${not empty errors.provinceId ? 'lu-invalid' : ''}">
                            <select id="addr-province" name="provinceId"
                                    data-regions-url="<c:url value='/api/regions'/>" required
                                    aria-invalid="${not empty errors.provinceId}"
                                    ${not empty errors.provinceId ? 'aria-describedby="addr-province-error"' : ''}>
                                <option value="">-- Chọn Tỉnh / Thành phố --</option>
                                <c:forEach var="p" items="${provinces}">
                                    <option value="${p.id}" ${valProvinceId eq p.id.toString() ? 'selected' : ''}>
                                    <c:out value="${p.name}"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                        <c:if test="${not empty errors.provinceId}">
                            <span class="lu-error-text" id="addr-province-error"><c:out value="${errors.provinceId}"/></span>
                        </c:if>
                    </div>

                    <div class="lu-field">
                        <label for="addr-ward">Xã / Phường</label>
                        <div class="lu-inputwrap ${not empty errors.wardId ? 'lu-invalid' : ''}">
                            <select id="addr-ward" name="wardId" aria-invalid="${not empty errors.wardId}"
                                    aria-describedby="addr-ward-status${not empty errors.wardId ? ' addr-ward-error' : ''}"
                                    data-selected-ward="${fn:escapeXml(valWardId)}" required>
                                <option value="">-- Chọn Xã / Phường --</option>
                                <c:forEach var="w" items="${wards}">
                                    <option value="${w.id}" ${valWardId eq w.id.toString() ? 'selected' : ''}>
                                    <c:out value="${w.name}"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                        <span class="lu-muted" id="addr-ward-status" role="status"><c:if
                            test="${param.action eq 'loadWards' and empty wards}">Chọn tỉnh hoặc thành phố có danh sách xã/phường.</c:if></span>
                        <c:if test="${not empty errors.wardId}">
                            <span class="lu-error-text" id="addr-ward-error"><c:out value="${errors.wardId}"/></span>
                        </c:if>
                    </div>
                </div>

                <div class="lu-field">
                    <label for="addr-street">Địa chỉ chi tiết (số nhà, tên đường)</label>
                    <div class="lu-inputwrap ${not empty errors.street ? 'lu-invalid' : ''}">
                        <input id="addr-street" type="text" autocomplete="shipping address-line1" name="street" minlength="5" maxlength="255"
                               placeholder="Ví dụ: 12 Đường Lê Lợi"
                               value="${fn:escapeXml(valStreet)}" required
                              aria-invalid="${not empty errors.street}"
                              ${not empty errors.street ? 'aria-describedby="addr-street-error"' : ''}>
                    </div>
                    <c:if test="${not empty errors.street}">
                        <span class="lu-error-text" id="addr-street-error"><c:out value="${errors.street}"/></span>
                    </c:if>
                </div>

                <c:choose>
                    <c:when test="${isEdit and address['default']}">
                        <input type="hidden" name="isDefault" value="true">
                        <label class="lu-checkbox">
                            <input type="checkbox" checked disabled>
                            <span>Địa chỉ này đang là mặc định (chọn địa chỉ khác để thay đổi)</span>
                        </label>
                    </c:when>
                    <c:otherwise>
                        <label class="lu-checkbox">
                            <input type="checkbox" name="isDefault" value="true" ${valDefault ? 'checked' : ''}>
                            <span>Đặt làm địa chỉ mặc định</span>
                        </label>
                    </c:otherwise>
                </c:choose>

                <div class="lu-form-actions">
                    <button class="lu-btn lu-primary" type="submit">
                        <c:out value="${isEdit ? 'Lưu thay đổi' : 'Thêm địa chỉ'}"/>
                    </button>
                    <span id="addr-ward-fallback">
                        <button class="lu-btn lu-btn-outline" type="submit" name="action" value="loadWards" formnovalidate>
                            Tải xã/phường
                        </button>
                    </span>
                    <a class="lu-btn lu-btn-outline" href="<c:out value='${backUrl}'/>">Hủy</a>
                </div>
                <p class="form-submit-status" role="status" data-submit-status></p>
            </form>
        </div>
    </section>
</t:layout>
