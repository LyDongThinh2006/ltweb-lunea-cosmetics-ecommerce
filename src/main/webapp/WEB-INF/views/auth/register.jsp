<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Đăng ký" extraCss="/assets/css/account.css">
    <section class="lu-auth-page lu-storefront-auth" aria-labelledby="storefront-register-title">
        <div class="lu-auth-layout">
            <aside class="lu-auth-art">
                <%@ include file="/assets/images/auth-editorial.svg" %>
                <span class="storefront-kicker">MOONLIT BEAUTY</span>
                <h2>Tỏa sáng theo cách của riêng bạn.</h2>
            </aside>

            <div class="lu-auth-form">
                <a class="lu-link lu-auth-back" href="<c:url value='/home'/>">&larr; Trang chủ</a>
                <span class="storefront-kicker">BEAUTY IN EVERY PHASE</span>
                <h1 id="storefront-register-title">Tạo tài khoản</h1>
                <p class="lu-muted">Bắt đầu hành trình làm đẹp cùng LUNEA.</p>

                <form method="post" action="<c:url value='/auth/register'/>" data-submit-once>
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

                    <div class="lu-field">
                        <label for="reg-fullname">Họ và tên</label>
                        <div class="lu-inputwrap ${not empty errors.fullName ? 'lu-invalid' : ''}">
                            <input id="reg-fullname" type="text" name="fullName" minlength="2" maxlength="100"
                                   value="${fn:escapeXml(param.fullName)}" required placeholder="Nguyễn Minh Anh"
                                   aria-invalid="${not empty errors.fullName}"
                                   ${not empty errors.fullName ? 'aria-describedby="reg-fullname-error"' : ''}>
                        </div>
                        <c:if test="${not empty errors.fullName}">
                            <span class="lu-error-text" id="reg-fullname-error"><c:out value="${errors.fullName}"/></span>
                        </c:if>
                    </div>

                    <div class="lu-field">
                        <label for="reg-email">Email</label>
                        <div class="lu-inputwrap ${not empty errors.email ? 'lu-invalid' : ''}">
                            <input id="reg-email" type="email" name="email" maxlength="150"
                                   value="${fn:escapeXml(param.email)}" required autocomplete="email" placeholder="you@example.com"
                                   aria-invalid="${not empty errors.email}"
                                   ${not empty errors.email ? 'aria-describedby="reg-email-error"' : ''}>
                        </div>
                        <c:if test="${not empty errors.email}">
                            <span class="lu-error-text" id="reg-email-error"><c:out value="${errors.email}"/></span>
                        </c:if>
                    </div>

                    <div class="lu-field">
                        <label for="reg-phone">Số điện thoại</label>
                        <div class="lu-inputwrap ${not empty errors.phone ? 'lu-invalid' : ''}">
                            <input id="reg-phone" type="tel" name="phone" placeholder="0901234567"
                                   value="${fn:escapeXml(param.phone)}" required
                                   aria-invalid="${not empty errors.phone}"
                                   ${not empty errors.phone ? 'aria-describedby="reg-phone-error"' : ''}>
                        </div>
                        <c:if test="${not empty errors.phone}">
                            <span class="lu-error-text" id="reg-phone-error"><c:out value="${errors.phone}"/></span>
                        </c:if>
                    </div>

                    <div class="lu-field">
                        <label for="reg-password">Mật khẩu</label>
                        <div class="lu-inputwrap ${not empty errors.password ? 'lu-invalid' : ''}">
                            <input id="reg-password" type="password" name="password"
                                   required autocomplete="new-password" placeholder="Nhập mật khẩu"
                                   aria-invalid="${not empty errors.password}"
                                   aria-describedby="reg-password-hint${not empty errors.password ? ' reg-password-error' : ''}">
                            <button class="lu-link-btn password-toggle" type="button" data-password-toggle
                                    aria-controls="reg-password" aria-label="Hiện mật khẩu" hidden>
                                <t:storefront-icon name="eye" size="18"/>
                            </button>
                        </div>
                        <p class="lu-pass-rule" id="reg-password-hint">8–64 ký tự, có ít nhất 1 chữ hoa, 1 chữ số và 1 ký tự đặc biệt như !, @, # (tối đa 72 byte UTF-8).</p>
                        <c:if test="${not empty errors.password}">
                            <span class="lu-error-text" id="reg-password-error"><c:out value="${errors.password}"/></span>
                        </c:if>
                    </div>

                    <div class="lu-field">
                        <label for="reg-confirm">Xác nhận mật khẩu</label>
                        <div class="lu-inputwrap ${not empty errors.confirmPassword ? 'lu-invalid' : ''}">
                            <input id="reg-confirm" type="password" name="confirmPassword"
                                   required autocomplete="new-password" placeholder="Nhập lại mật khẩu"
                                   aria-invalid="${not empty errors.confirmPassword}"
                                   ${not empty errors.confirmPassword ? 'aria-describedby="reg-confirm-error"' : ''}>
                            <button class="lu-link-btn password-toggle" type="button" data-password-toggle
                                    aria-controls="reg-confirm" aria-label="Hiện mật khẩu xác nhận" hidden>
                                <t:storefront-icon name="eye" size="18"/>
                            </button>
                        </div>
                        <c:if test="${not empty errors.confirmPassword}">
                            <span class="lu-error-text" id="reg-confirm-error"><c:out value="${errors.confirmPassword}"/></span>
                        </c:if>
                    </div>

                    <button class="lu-btn lu-primary" type="submit">Đăng ký</button>
                    <p class="form-submit-status" role="status" data-submit-status></p>
                </form>

                <div class="lu-auth-switch">
                    <span class="lu-muted">Đã có tài khoản?</span>
                    <a class="lu-link" href="<c:url value='/auth/login'/>">Đăng nhập</a>
                </div>
            </div>
        </div>
    </section>
</t:layout>
