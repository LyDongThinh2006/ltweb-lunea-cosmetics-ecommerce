<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Đăng nhập" extraCss="/assets/css/account.css">
    <section class="lu-auth-page lu-storefront-auth" aria-labelledby="storefront-login-title">
        <div class="lu-auth-layout">
            <aside class="lu-auth-art">
                <%@ include file="/assets/images/auth-editorial.svg" %>
                <span class="storefront-kicker">MOONLIT BEAUTY</span>
                <h2>Tỏa sáng theo cách của riêng bạn.</h2>
            </aside>

            <div class="lu-auth-form">
                <a class="lu-link lu-auth-back" href="<c:url value='/home'/>">&larr; Trang chủ</a>
                <span class="storefront-kicker">BEAUTY IN EVERY PHASE</span>
                <h1 id="storefront-login-title">Chào mừng trở lại</h1>
                <p class="lu-muted">Đăng nhập để tiếp tục trải nghiệm LUNEA.</p>

                <form class="lu-form" method="post" action="<c:url value='/auth/login'/>" data-submit-once>
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                    <input type="hidden" name="returnUrl" value="${fn:escapeXml(returnUrl)}">

                    <div class="lu-field">
                        <label for="login-email">Email</label>
                        <div class="lu-inputwrap ${not empty errors.email ? 'lu-invalid' : ''}">
                            <input id="login-email" type="email" name="email" maxlength="150"
                                   value="${fn:escapeXml(param.email)}" required autocomplete="email" placeholder="you@example.com"
                                  aria-invalid="${not empty errors.email}"
                                  ${not empty errors.email ? 'aria-describedby="login-email-error"' : ''}>
                        </div>
                        <c:if test="${not empty errors.email}">
                            <span class="lu-error-text" id="login-email-error"><c:out value="${errors.email}"/></span>
                        </c:if>
                    </div>

                    <div class="lu-field">
                        <div class="lu-field-head">
                            <label for="login-password">Mật khẩu</label>
                            <a class="lu-link lu-field-link" href="<c:url value='/auth/forgot-password'/>">Quên mật khẩu?</a>
                        </div>
                        <div class="lu-inputwrap ${not empty errors.password ? 'lu-invalid' : ''}">
                            <input id="login-password" type="password" name="password"
                                   required autocomplete="current-password" placeholder="Nhập mật khẩu"
                                  aria-invalid="${not empty errors.password}"
                                  ${not empty errors.password ? 'aria-describedby="login-password-error"' : ''}>
                            <button class="lu-link-btn password-toggle" type="button" data-password-toggle
                                    aria-controls="login-password" aria-label="Hiện mật khẩu" hidden>
                                <t:storefront-icon name="eye" size="18"/>
                            </button>
                        </div>
                        <c:if test="${not empty errors.password}">
                            <span class="lu-error-text" id="login-password-error"><c:out value="${errors.password}"/></span>
                        </c:if>
                    </div>

                    <button class="lu-btn lu-primary" type="submit">Đăng nhập</button>
                    <p class="form-submit-status" role="status" data-submit-status></p>
                </form>

                <div class="lu-auth-switch">
                    <span class="lu-muted">Chưa có tài khoản?</span>
                    <a class="lu-link" href="<c:url value='/auth/register'/>">Đăng ký ngay</a>
                </div>
            </div>
        </div>
    </section>
</t:layout>
