<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Đặt lại mật khẩu" extraCss="/assets/css/account.css">
    <section class="lu-auth-page">
        <div class="lu-auth-layout">
            <aside class="lu-auth-art">
                <h2>Tạo mật khẩu mới cho tài khoản.</h2>
                <p class="lu-muted">
                    Nhập mã OTP 6 chữ số đã gửi tới email của bạn cùng mật khẩu mới (8–64 ký tự, gồm ít nhất 1 chữ cái và 1 chữ số).
                </p>
            </aside>

            <div class="lu-auth-form">
                <a class="lu-link" href="<c:url value='/auth/login'/>">&larr; Quay lại đăng nhập</a>
                <div class="lu-auth-head">
                    <h1>Đặt lại mật khẩu</h1>
                    <p class="lu-muted">Mã OTP có hiệu lực trong 10 phút và chỉ dùng một lần.</p>
                </div>

                <form class="lu-form" method="post" action="<c:url value='/auth/reset-password'/>">
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

                    <div class="lu-field">
                        <label for="reset-email">Email</label>
                        <div class="lu-inputwrap ${not empty errors.email ? 'lu-invalid' : ''}">
                            <input id="reset-email" type="email" name="email" maxlength="150"
                                   value="${fn:escapeXml(resetEmail)}" required autocomplete="email">
                        </div>
                        <c:if test="${not empty errors.email}">
                            <span class="lu-error-text"><c:out value="${errors.email}"/></span>
                        </c:if>
                    </div>

                    <div class="lu-field">
                        <label for="reset-otp">Mã OTP (6 chữ số)</label>
                        <div class="lu-inputwrap ${not empty errors.otp ? 'lu-invalid' : ''}">
                            <input id="reset-otp" type="text" name="otp" inputmode="numeric"
                                   pattern="[0-9]{6}" maxlength="6" placeholder="Nhập 6 chữ số"
                                   value="${fn:escapeXml(param.otp)}" required autocomplete="one-time-code">
                        </div>
                        <c:if test="${not empty errors.otp}">
                            <span class="lu-error-text"><c:out value="${errors.otp}"/></span>
                        </c:if>
                    </div>

                    <div class="lu-field">
                        <label for="reset-new-password">Mật khẩu mới</label>
                        <div class="lu-inputwrap ${not empty errors.newPassword ? 'lu-invalid' : ''}">
                            <input id="reset-new-password" type="password" name="newPassword"
                                   minlength="8" maxlength="64" required autocomplete="new-password">
                        </div>
                        <c:if test="${not empty errors.newPassword}">
                            <span class="lu-error-text"><c:out value="${errors.newPassword}"/></span>
                        </c:if>
                    </div>

                    <div class="lu-field">
                        <label for="reset-confirm-password">Xác nhận mật khẩu mới</label>
                        <div class="lu-inputwrap ${not empty errors.confirmPassword ? 'lu-invalid' : ''}">
                            <input id="reset-confirm-password" type="password" name="confirmPassword"
                                   minlength="8" maxlength="64" required autocomplete="new-password">
                        </div>
                        <c:if test="${not empty errors.confirmPassword}">
                            <span class="lu-error-text"><c:out value="${errors.confirmPassword}"/></span>
                        </c:if>
                    </div>

                    <button class="lu-btn lu-primary" type="submit">Xác nhận đổi mật khẩu</button>
                </form>

                <c:if test="${not empty resetEmail}">
                    <form class="lu-resend-form" method="post" action="<c:url value='/auth/forgot-password'/>">
                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                        <input type="hidden" name="email" value="${fn:escapeXml(resetEmail)}">
                        <input type="hidden" name="source" value="resend">
                        <span class="lu-muted">Chưa nhận được mã?</span>
                        <button class="lu-link-btn" type="submit">Gửi lại mã OTP</button>
                    </form>
                </c:if>

                <div class="lu-auth-switch">
                    <span class="lu-muted">Nhầm địa chỉ email?</span>
                    <a class="lu-link" href="<c:url value='/auth/forgot-password'/>">Nhập lại email khác</a>
                </div>
            </div>
        </div>
    </section>
</t:layout>
