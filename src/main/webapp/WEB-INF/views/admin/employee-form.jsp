<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="isEdit" value="${not empty employee}"/>
<t:layout title="${isEdit ? 'Chỉnh sửa nhân viên' : 'Thêm nhân viên mới'}"
          admin="true" activeNav="employees" extraCss="/assets/css/admin-account.css">
    <section class="la-admin">
        <div class="la-panel">
            <a class="la-back-link" href="<c:url value='/admin/employees'/>">&larr; Quay lại danh sách nhân viên</a>

            <div>
                <h1><c:out value="${isEdit ? 'Chỉnh sửa nhân viên' : 'Thêm nhân viên mới'}"/></h1>
                <p class="la-muted">
                    <c:out value="${isEdit ? 'Cập nhật thông tin, vai trò và trạng thái hoạt động của nhân viên.' : 'Cấp tài khoản mới với một trong 3 vai trò cố định (ADMIN, SALES, WAREHOUSE).'}"/>
                </p>
            </div>

            <c:set var="valFullName" value="${not empty errors ? param.fullName : employee.fullName}"/>
            <c:set var="valEmail" value="${isEdit ? employee.email : (not empty errors ? param.email : '')}"/>
            <c:set var="valPhone" value="${not empty errors ? param.phone : employee.phone}"/>
            <c:set var="valHireDate" value="${not empty errors ? param.hireDate : employee.hireDateText}"/>
            <c:set var="valRoleId" value="${not empty errors ? param.roleId : employee.roleId}"/>
            <c:set var="valStatus" value="${not empty errors ? param.status : employee.status}"/>

            <c:url var="formAction" value="${isEdit ? '/admin/employees/update' : '/admin/employees/create'}"/>

            <form class="la-form" method="post" action="${formAction}" data-submit-once>
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <c:if test="${isEdit}">
                    <input type="hidden" name="id" value="${employee.id}">
                </c:if>

                <div class="la-form-grid">
                    <div class="la-field">
                        <label for="emp-fullname">Họ và tên</label>
                        <div class="la-inputwrap ${not empty errors.fullName ? 'is-invalid' : ''}">
                            <input id="emp-fullname" type="text" name="fullName" minlength="2" maxlength="100"
                                   value="${fn:escapeXml(valFullName)}" required>
                        </div>
                        <c:if test="${not empty errors.fullName}">
                            <span class="la-error-text"><c:out value="${errors.fullName}"/></span>
                        </c:if>
                    </div>

                    <div class="la-field">
                        <label for="emp-phone">Số điện thoại</label>
                        <div class="la-inputwrap ${not empty errors.phone ? 'is-invalid' : ''}">
                            <input id="emp-phone" type="tel" name="phone" placeholder="0901234567"
                                   value="${fn:escapeXml(valPhone)}" required>
                        </div>
                        <c:if test="${not empty errors.phone}">
                            <span class="la-error-text"><c:out value="${errors.phone}"/></span>
                        </c:if>
                    </div>
                </div>

                <div class="la-form-grid">
                    <div class="la-field">
                        <label for="emp-email">Email</label>
                        <div class="la-inputwrap ${isEdit ? 'is-readonly' : ''} ${not empty errors.email ? 'is-invalid' : ''}">
                            <c:choose>
                                <c:when test="${isEdit}">
                                    <input id="emp-email" type="email" name="email"
                                           value="${fn:escapeXml(valEmail)}" readonly>
                                </c:when>
                                <c:otherwise>
                                    <input id="emp-email" type="email" name="email" maxlength="150"
                                           placeholder="nhanvien@lunea.vn"
                                           value="${fn:escapeXml(valEmail)}" required>
                                </c:otherwise>
                            </c:choose>
                        </div>
                        <c:if test="${not empty errors.email}">
                            <span class="la-error-text"><c:out value="${errors.email}"/></span>
                        </c:if>
                    </div>

                    <div class="la-field">
                        <label for="emp-hiredate">Ngày vào làm</label>
                        <div class="la-inputwrap ${not empty errors.hireDate ? 'is-invalid' : ''}">
                            <input id="emp-hiredate" type="date" name="hireDate"
                                   value="${fn:escapeXml(valHireDate)}" required>
                        </div>
                        <c:if test="${not empty errors.hireDate}">
                            <span class="la-error-text"><c:out value="${errors.hireDate}"/></span>
                        </c:if>
                    </div>
                </div>

                <div class="la-form-grid">
                    <div class="la-field">
                        <label for="emp-role">Vai trò</label>
                        <div class="la-inputwrap ${not empty errors.roleId ? 'is-invalid' : ''}">
                            <select id="emp-role" name="roleId" required>
                                <option value="">-- Chọn vai trò --</option>
                                <c:forEach var="r" items="${roles}">
                                    <option value="${r.id}"
                                            ${not empty valRoleId and valRoleId.toString() eq r.id.toString()
                                                ? 'selected' : ''}>
                                        <c:out value="${r.name}"/> - <c:out value="${r.description}"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                        <c:if test="${not empty errors.roleId}">
                            <span class="la-error-text"><c:out value="${errors.roleId}"/></span>
                        </c:if>
                    </div>

                    <c:if test="${isEdit}">
                        <div class="la-field">
                            <label for="emp-status">Trạng thái tài khoản</label>
                            <div class="la-inputwrap ${not empty errors.status ? 'is-invalid' : ''}">
                                <select id="emp-status" name="status" required>
                                    <option value="ACTIVE" ${valStatus == 'ACTIVE' ? 'selected' : ''}>Hoạt động (ACTIVE)</option>
                                    <option value="LOCKED" ${valStatus == 'LOCKED' ? 'selected' : ''}>Đã khóa (LOCKED)</option>
                                </select>
                            </div>
                            <c:if test="${not empty errors.status}">
                                <span class="la-error-text"><c:out value="${errors.status}"/></span>
                            </c:if>
                        </div>
                    </c:if>
                </div>

                <c:if test="${not isEdit}">
                    <div class="la-field">
                        <label for="emp-password">Mật khẩu ban đầu</label>
                        <div class="la-inputwrap ${not empty errors.initialPassword ? 'is-invalid' : ''}">
                            <input id="emp-password" type="password" name="initialPassword"
                                   minlength="8" maxlength="64" required aria-describedby="emp-password-hint">
                        </div>
                        <p class="la-hint" id="emp-password-hint">8–64 ký tự, có ít nhất 1 chữ hoa, 1 chữ số và 1 ký tự đặc biệt như !, @, # (tối đa 72 byte UTF-8).</p>
                        <c:if test="${not empty errors.initialPassword}">
                            <span class="la-error-text"><c:out value="${errors.initialPassword}"/></span>
                        </c:if>
                    </div>
                </c:if>

                <div class="la-form-actions">
                    <button class="la-btn la-btn-primary" type="submit">
                        <c:out value="${isEdit ? 'Lưu thay đổi' : 'Tạo nhân viên'}"/>
                    </button>
                    <a class="la-btn la-btn-outline" href="<c:url value='/admin/employees'/>">Hủy</a>
                </div>
                <p class="form-submit-status" role="status" data-submit-status></p>
            </form>
        </div>
    </section>
</t:layout>
