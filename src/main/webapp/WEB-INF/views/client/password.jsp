<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Đổi mật khẩu" extraCss="/assets/css/account.css">
    <section class="lu-account-shell">
        <%@ include file="/WEB-INF/views/fragments/account-sidebar.jspf" %>

        <div class="lu-account-panel">
            <div class="lu-auth-head">
                <h1>Đổi mật khẩu</h1>
                <p class="lu-muted">Sử dụng mật khẩu mạnh để bảo vệ tài khoản LUNEA của bạn.</p>
            </div>

            <form class="lu-account-form" method="post" action="<c:url value='/account/password'/>">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

                <div class="lu-field">
                    <label for="pw-current">Mật khẩu hiện tại</label>
                    <div class="lu-inputwrap ${not empty errors.currentPassword ? 'lu-invalid' : ''}">
                        <input id="pw-current" type="password" name="currentPassword"
                               required autocomplete="current-password">
                    </div>
                    <c:if test="${not empty errors.currentPassword}">
                        <span class="lu-error-text"><c:out value="${errors.currentPassword}"/></span>
                    </c:if>
                </div>

                <div class="lu-field">
                    <label for="pw-new">Mật khẩu mới</label>
                    <div class="lu-inputwrap ${not empty errors.newPassword ? 'lu-invalid' : ''}">
                        <input id="pw-new" type="password" name="newPassword"
                               required autocomplete="new-password">
                    </div>
                    <p class="lu-pass-rule">8–64 ký tự, gồm ít nhất 1 chữ cái và 1 chữ số (tối đa 72 byte UTF-8).</p>
                    <c:if test="${not empty errors.newPassword}">
                        <span class="lu-error-text"><c:out value="${errors.newPassword}"/></span>
                    </c:if>
                </div>

                <div class="lu-field">
                    <label for="pw-confirm">Xác nhận mật khẩu mới</label>
                    <div class="lu-inputwrap ${not empty errors.confirmPassword ? 'lu-invalid' : ''}">
                        <input id="pw-confirm" type="password" name="confirmPassword"
                               required autocomplete="new-password">
                    </div>
                    <c:if test="${not empty errors.confirmPassword}">
                        <span class="lu-error-text"><c:out value="${errors.confirmPassword}"/></span>
                    </c:if>
                </div>

                <div class="lu-form-actions">
                    <button class="lu-btn lu-primary" type="submit">Cập nhật mật khẩu</button>
                </div>
            </form>
        </div>
    </section>
</t:layout>
