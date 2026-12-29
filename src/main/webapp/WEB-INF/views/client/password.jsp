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

            <form class="lu-account-form" method="post" action="<c:url value='/account/password'/>" data-submit-once>
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

                <div class="lu-field">
                    <label for="pw-current">Mật khẩu hiện tại</label>
                    <div class="lu-inputwrap ${not empty errors.currentPassword ? 'lu-invalid' : ''}">
                        <input id="pw-current" type="password" name="currentPassword"
                               required autocomplete="current-password" placeholder="Nhập mật khẩu hiện tại"
                              aria-invalid="${not empty errors.currentPassword}"
                              ${not empty errors.currentPassword ? 'aria-describedby="pw-current-error"' : ''}>
                        <button class="lu-link-btn password-toggle" type="button" data-password-toggle
                                aria-controls="pw-current" aria-label="Hiện mật khẩu hiện tại" hidden>
                            <t:storefront-icon name="eye" size="18"/>
                        </button>
                    </div>
                    <c:if test="${not empty errors.currentPassword}">
                        <span class="lu-error-text" id="pw-current-error"><c:out value="${errors.currentPassword}"/></span>
                    </c:if>
                </div>

                <div class="lu-field">
                    <label for="pw-new">Mật khẩu mới</label>
                    <div class="lu-inputwrap ${not empty errors.newPassword ? 'lu-invalid' : ''}">
                        <input id="pw-new" type="password" name="newPassword"
                               required autocomplete="new-password" placeholder="Nhập mật khẩu mới"
                              aria-invalid="${not empty errors.newPassword}"
                              aria-describedby="pw-new-rule${not empty errors.newPassword ? ' pw-new-error' : ''}">
                        <button class="lu-link-btn password-toggle" type="button" data-password-toggle
                                aria-controls="pw-new" aria-label="Hiện mật khẩu mới" hidden>
                            <t:storefront-icon name="eye" size="18"/>
                        </button>
                    </div>
                    <p class="lu-pass-rule" id="pw-new-rule">8–64 ký tự, có ít nhất 1 chữ hoa, 1 chữ số và 1 ký tự đặc biệt như !, @, # (tối đa 72 byte UTF-8).</p>
                    <c:if test="${not empty errors.newPassword}">
                        <span class="lu-error-text" id="pw-new-error"><c:out value="${errors.newPassword}"/></span>
                    </c:if>
                </div>

                <div class="lu-field">
                    <label for="pw-confirm">Xác nhận mật khẩu mới</label>
                    <div class="lu-inputwrap ${not empty errors.confirmPassword ? 'lu-invalid' : ''}">
                        <input id="pw-confirm" type="password" name="confirmPassword"
                               required autocomplete="new-password" placeholder="Nhập lại mật khẩu mới"
                              aria-invalid="${not empty errors.confirmPassword}"
                              ${not empty errors.confirmPassword ? 'aria-describedby="pw-confirm-error"' : ''}>
                        <button class="lu-link-btn password-toggle" type="button" data-password-toggle
                                aria-controls="pw-confirm" aria-label="Hiện mật khẩu xác nhận" hidden>
                            <t:storefront-icon name="eye" size="18"/>
                        </button>
                    </div>
                    <c:if test="${not empty errors.confirmPassword}">
                        <span class="lu-error-text" id="pw-confirm-error"><c:out value="${errors.confirmPassword}"/></span>
                    </c:if>
                </div>

                <div class="lu-form-actions">
                    <button class="lu-btn lu-primary" type="submit">Cập nhật mật khẩu</button>
                </div>
                <p class="form-submit-status" role="status" data-submit-status></p>
            </form>
        </div>
    </section>
</t:layout>
