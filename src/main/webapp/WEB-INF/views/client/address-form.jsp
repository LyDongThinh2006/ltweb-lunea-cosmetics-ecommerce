<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="isEdit" value="${not empty address}"/>
<t:layout title="${isEdit ? 'Sửa địa chỉ' : 'Thêm địa chỉ mới'}"
          extraCss="/assets/css/account.css"
          extraJs="/assets/js/address-regions.js">
    <section class="lu-account-shell">
        <%@ include file="/WEB-INF/views/fragments/account-sidebar.jspf" %>

        <div class="lu-account-panel">
            <a class="lu-link" href="<c:url value='/account/addresses'/>">&larr; Quay lại sổ địa chỉ</a>

            <div class="lu-auth-head">
                <h1><c:out value="${isEdit ? 'Chỉnh sửa địa chỉ' : 'Thêm địa chỉ mới'}"/></h1>
                <p class="lu-muted">Chọn đầy đủ Tỉnh/Thành phố, Xã/Phường và số nhà, tên đường.</p>
            </div>

            <c:set var="valReceiverName" value="${not empty errors ? param.receiverName : address.receiverName}"/>
            <c:set var="valReceiverPhone" value="${not empty errors ? param.receiverPhone : address.receiverPhone}"/>
            <c:set var="valProvinceId" value="${not empty errors ? param.provinceId : address.provinceId}"/>
            <c:set var="valWardId" value="${not empty errors ? param.wardId : address.wardId}"/>
            <c:set var="valStreet" value="${not empty errors ? param.street : address.street}"/>
            <c:set var="valDefault" value="${not empty errors ? (param.isDefault == 'true') : (isEdit ? address['default'] : false)}"/>

            <c:url var="formAction" value="${isEdit ? '/account/addresses/update' : '/account/addresses/create'}"/>

            <form class="lu-account-form" method="post" action="${formAction}">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <c:if test="${isEdit}">
                    <input type="hidden" name="id" value="${address.id}">
                </c:if>

                <div class="lu-form-row">
                    <div class="lu-field">
                        <label for="addr-name">Tên người nhận</label>
                        <div class="lu-inputwrap ${not empty errors.receiverName ? 'lu-invalid' : ''}">
                            <input id="addr-name" type="text" name="receiverName" minlength="2" maxlength="100"
                                   value="${fn:escapeXml(valReceiverName)}" required>
                        </div>
                        <c:if test="${not empty errors.receiverName}">
                            <span class="lu-error-text"><c:out value="${errors.receiverName}"/></span>
                        </c:if>
                    </div>

                    <div class="lu-field">
                        <label for="addr-phone">Số điện thoại nhận hàng</label>
                        <div class="lu-inputwrap ${not empty errors.receiverPhone ? 'lu-invalid' : ''}">
                            <input id="addr-phone" type="tel" name="receiverPhone" placeholder="0901234567"
                                   value="${fn:escapeXml(valReceiverPhone)}" required>
                        </div>
                        <c:if test="${not empty errors.receiverPhone}">
                            <span class="lu-error-text"><c:out value="${errors.receiverPhone}"/></span>
                        </c:if>
                    </div>
                </div>

                <div class="lu-form-row">
                    <div class="lu-field">
                        <label for="addr-province">Tỉnh / Thành phố</label>
                        <div class="lu-inputwrap">
                            <select id="addr-province" name="provinceId"
                                    data-regions-url="<c:url value='/api/regions'/>" required>
                                <option value="">-- Chọn Tỉnh / Thành phố --</option>
                                <c:forEach var="p" items="${provinces}">
                                    <option value="${p.id}" ${valProvinceId == p.id ? 'selected' : ''}>
                                    <c:out value="${p.name}"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                    </div>

                    <div class="lu-field">
                        <label for="addr-ward">Xã / Phường</label>
                        <div class="lu-inputwrap ${not empty errors.wardId ? 'lu-invalid' : ''}">
                            <select id="addr-ward" name="wardId"
                                    data-selected-ward="${fn:escapeXml(valWardId)}" required>
                                <option value="">-- Chọn Xã / Phường --</option>
                                <c:forEach var="w" items="${wards}">
                                    <option value="${w.id}" ${valWardId == w.id ? 'selected' : ''}>
                                    <c:out value="${w.name}"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                        <c:if test="${not empty errors.wardId}">
                            <span class="lu-error-text"><c:out value="${errors.wardId}"/></span>
                        </c:if>
                    </div>
                </div>

                <div class="lu-field">
                    <label for="addr-street">Địa chỉ chi tiết (số nhà, tên đường)</label>
                    <div class="lu-inputwrap ${not empty errors.street ? 'lu-invalid' : ''}">
                        <input id="addr-street" type="text" name="street" minlength="5" maxlength="255"
                               placeholder="Ví dụ: 12 Đường Lê Lợi"
                               value="${fn:escapeXml(valStreet)}" required>
                    </div>
                    <c:if test="${not empty errors.street}">
                        <span class="lu-error-text"><c:out value="${errors.street}"/></span>
                    </c:if>
                </div>

                <label class="lu-checkbox">
                        <input type="checkbox" name="isDefault" value="true" ${valDefault ? 'checked' : ''}>
                    <span>Đặt làm địa chỉ mặc định</span>
                </label>

                <div class="lu-form-actions">
                    <button class="lu-btn lu-primary" type="submit">
                        <c:out value="${isEdit ? 'Lưu thay đổi' : 'Thêm địa chỉ'}"/>
                    </button>
                    <a class="lu-btn lu-btn-outline" href="<c:url value='/account/addresses'/>">Hủy</a>
                </div>
            </form>
        </div>
    </section>
</t:layout>
