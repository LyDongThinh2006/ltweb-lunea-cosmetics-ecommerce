<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Đăng nhập" extraCss="/assets/css/account.css">
    <section class="lu-auth-page">
        <div class="lu-auth-layout">
            <aside class="lu-auth-art">
                <img src="<c:url value='/assets/images/auth-editorial.svg'/>" width="650" height="520" alt="">
                <h2>Chăm sóc làn da dịu nhẹ mỗi đêm.</h2>
                <p class="lu-muted">
                    Đăng nhập để quản lý giỏ hàng, theo dõi đơn hàng và lưu các sản phẩm yêu thích của bạn.
                </p>
            </aside>

            <div class="lu-auth-form">
                <a class="lu-link" href="<c:url value='/home'/>">&larr; Về trang chủ</a>
                <div class="lu-auth-head">
                    <h1>Đăng nhập</h1>
                    <p class="lu-muted">Nhập email và mật khẩu tài khoản LUNEA của bạn.</p>
                </div>

                <form class="lu-form" method="post" action="<c:url value='/auth/login'/>" data-submit-once>
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                    <input type="hidden" name="returnUrl" value="${fn:escapeXml(returnUrl)}">

                    <div class="lu-field">
                        <label for="login-email">Email</label>
                        <div class="lu-inputwrap ${not empty errors.email ? 'lu-invalid' : ''}">
                            <input id="login-email" type="email" name="email" maxlength="150"
                                   value="${fn:escapeXml(param.email)}" required autocomplete="email"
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
                                   required autocomplete="current-password"
                                  aria-invalid="${not empty errors.password}"
                                  ${not empty errors.password ? 'aria-describedby="login-password-error"' : ''}>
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
