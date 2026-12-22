<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Quên mật khẩu" extraCss="/assets/css/account.css">
    <section class="lu-auth-page">
        <div class="lu-auth-layout">
            <aside class="lu-auth-art">
                <h2>Khôi phục quyền truy cập an toàn.</h2>
                <p class="lu-muted">
                    Nhập email đã đăng ký với LUNEA để nhận mã xác nhận OTP 6 chữ số có hiệu lực trong 10 phút.
                </p>
            </aside>

            <div class="lu-auth-form">
                <a class="lu-link" href="<c:url value='/auth/login'/>">&larr; Quay lại đăng nhập</a>
                <div class="lu-auth-head">
                    <h1>Quên mật khẩu</h1>
                    <p class="lu-muted">Chúng tôi sẽ gửi mã OTP 6 chữ số tới email tài khoản của bạn.</p>
                </div>

                <form class="lu-form" method="post" action="<c:url value='/auth/forgot-password'/>">
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

                    <div class="lu-field">
                        <label for="forgot-email">Email</label>
                        <div class="lu-inputwrap ${not empty errors.email ? 'lu-invalid' : ''}">
                            <input id="forgot-email" type="email" name="email" maxlength="150"
                                   value="${fn:escapeXml(param.email)}" required autocomplete="email">
                        </div>
                        <c:if test="${not empty errors.email}">
                            <span class="lu-error-text"><c:out value="${errors.email}"/></span>
                        </c:if>
                    </div>

                    <button class="lu-btn lu-primary" type="submit">Gửi mã OTP</button>
                </form>

                <div class="lu-auth-switch">
                    <span class="lu-muted">Đã có mã OTP?</span>
                    <a class="lu-link" href="<c:url value='/auth/reset-password'/>">Nhập mã đặt lại mật khẩu</a>
                </div>
            </div>
        </div>
    </section>
</t:layout>
