<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Hồ sơ cá nhân" extraCss="/assets/css/account.css">
    <section class="lu-account-shell">
        <%@ include file="/WEB-INF/views/fragments/account-sidebar.jspf" %>

        <div class="lu-account-panel">
            <div class="lu-auth-head">
                <h1>Hồ sơ cá nhân</h1>
                <p class="lu-muted">Cập nhật thông tin liên hệ và loại da để LUNEA gợi ý sản phẩm phù hợp hơn.</p>
            </div>

            <c:set var="valFullName" value="${not empty errors ? param.fullName : profile.fullName}"/>
            <c:set var="valPhone" value="${not empty errors ? param.phone : profile.phone}"/>
            <c:set var="valDob" value="${not empty errors ? param.dateOfBirth : profile.dateOfBirthText}"/>
            <c:set var="valGender" value="${not empty errors ? param.gender : profile.gender}"/>
            <c:set var="valSkinType" value="${not empty errors ? param.skinTypeId : profile.skinTypeId}"/>

            <form class="lu-account-form" method="post" action="<c:url value='/account/profile'/>">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

                <div class="lu-field">
                    <label for="profile-email">Email</label>
                    <div class="lu-inputwrap is-readonly">
                        <input id="profile-email" type="email" value="${fn:escapeXml(profile.email)}" readonly disabled>
                    </div>
                </div>

                <div class="lu-form-row">
                    <div class="lu-field">
                        <label for="profile-fullname">Họ và tên</label>
                        <div class="lu-inputwrap ${not empty errors.fullName ? 'lu-invalid' : ''}">
                            <input id="profile-fullname" type="text" name="fullName" minlength="2" maxlength="100"
                                   value="${fn:escapeXml(valFullName)}" required>
                        </div>
                        <c:if test="${not empty errors.fullName}">
                            <span class="lu-error-text"><c:out value="${errors.fullName}"/></span>
                        </c:if>
                    </div>

                    <div class="lu-field">
                        <label for="profile-phone">Số điện thoại</label>
                        <div class="lu-inputwrap ${not empty errors.phone ? 'lu-invalid' : ''}">
                            <input id="profile-phone" type="tel" name="phone"
                                   value="${fn:escapeXml(valPhone)}" required>
                        </div>
                        <c:if test="${not empty errors.phone}">
                            <span class="lu-error-text"><c:out value="${errors.phone}"/></span>
                        </c:if>
                    </div>
                </div>

                <div class="lu-form-row">
                    <div class="lu-field">
                        <label for="profile-dob">Ngày sinh</label>
                        <div class="lu-inputwrap ${not empty errors.dateOfBirth ? 'lu-invalid' : ''}">
                            <input id="profile-dob" type="date" name="dateOfBirth"
                                   value="${fn:escapeXml(valDob)}">
                        </div>
                        <c:if test="${not empty errors.dateOfBirth}">
                            <span class="lu-error-text"><c:out value="${errors.dateOfBirth}"/></span>
                        </c:if>
                    </div>

                    <div class="lu-field">
                        <label for="profile-gender">Giới tính</label>
                        <div class="lu-inputwrap ${not empty errors.gender ? 'lu-invalid' : ''}">
                            <select id="profile-gender" name="gender">
                                <option value="">-- Chưa chọn --</option>
                                <option value="FEMALE" ${valGender == 'FEMALE' ? 'selected' : ''}>Nữ</option>
                                <option value="MALE" ${valGender == 'MALE' ? 'selected' : ''}>Nam</option>
                                <option value="OTHER" ${valGender == 'OTHER' ? 'selected' : ''}>Khác</option>
                            </select>
                        </div>
                        <c:if test="${not empty errors.gender}">
                            <span class="lu-error-text"><c:out value="${errors.gender}"/></span>
                        </c:if>
                    </div>
                </div>

                <div class="lu-field">
                    <label for="profile-skintype">Loại da của bạn</label>
                    <div class="lu-inputwrap ${not empty errors.skinTypeId ? 'lu-invalid' : ''}">
                        <select id="profile-skintype" name="skinTypeId">
                            <option value="">-- Chưa xác định --</option>
                            <c:forEach var="st" items="${skinTypes}">
                                <option value="${st.id}" ${valSkinType == st.id ? 'selected' : ''}>
                                <c:out value="${st.name}"/>
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                    <c:if test="${not empty errors.skinTypeId}">
                        <span class="lu-error-text"><c:out value="${errors.skinTypeId}"/></span>
                    </c:if>
                </div>

                <div class="lu-form-actions">
                    <button class="lu-btn lu-primary" type="submit">Lưu thay đổi</button>
                </div>
            </form>
        </div>
    </section>
</t:layout>
