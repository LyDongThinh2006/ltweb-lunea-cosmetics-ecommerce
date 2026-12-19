<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Đăng ký" extraCss="/assets/css/account.css">
    <section class="lu-auth-page">
        <div class="lu-auth-layout">
            <aside class="lu-auth-art">
                <h2>Bắt đầu chu trình dưỡng da riêng cho bạn.</h2>
                <p class="lu-muted">
                    Tạo tài khoản khách hàng để lưu sổ địa chỉ, đặt hàng nhanh và đánh giá sản phẩm đã mua.
                </p>
            </aside>

            <div class="lu-auth-form">
                <a class="lu-link" href="<c:url value='/home'/>">&larr; Về trang chủ</a>
                <div class="lu-auth-head">
                    <h1>Đăng ký</h1>
                    <p class="lu-muted">Điền thông tin bên dưới để tạo tài khoản khách hàng.</p>
                </div>

                <form method="post" action="<c:url value='/auth/register'/>">
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

                    <div class="lu-field">
                        <label for="reg-fullname">Họ và tên</label>
                        <div class="lu-inputwrap ${not empty errors.fullName ? 'lu-invalid' : ''}">
                            <input id="reg-fullname" type="text" name="fullName" minlength="2" maxlength="100"
                                   value="${fn:escapeXml(param.fullName)}" required>
                        </div>
                        <c:if test="${not empty errors.fullName}">
                            <span class="lu-error-text"><c:out value="${errors.fullName}"/></span>
                        </c:if>
                    </div>

                    <div class="lu-field">
                        <label for="reg-email">Email</label>
                        <div class="lu-inputwrap ${not empty errors.email ? 'lu-invalid' : ''}">
                            <input id="reg-email" type="email" name="email" maxlength="150"
                                   value="${fn:escapeXml(param.email)}" required autocomplete="email">
                        </div>
                        <c:if test="${not empty errors.email}">
                            <span class="lu-error-text"><c:out value="${errors.email}"/></span>
                        </c:if>
                    </div>

                    <div class="lu-field">
                        <label for="reg-phone">Số điện thoại</label>
                        <div class="lu-inputwrap ${not empty errors.phone ? 'lu-invalid' : ''}">
                            <input id="reg-phone" type="tel" name="phone" placeholder="0901234567"
                                   value="${fn:escapeXml(param.phone)}" required>
                        </div>
                        <c:if test="${not empty errors.phone}">
                            <span class="lu-error-text"><c:out value="${errors.phone}"/></span>
                        </c:if>
                    </div>

                    <div class="lu-field">
                        <label for="reg-password">Mật khẩu</label>
                        <div class="lu-inputwrap ${not empty errors.password ? 'lu-invalid' : ''}">
                            <input id="reg-password" type="password" name="password"
                                   required autocomplete="new-password">
                        </div>
                        <p class="lu-pass-rule">8–64 ký tự, gồm ít nhất 1 chữ cái và 1 chữ số (tối đa 72 byte UTF-8).</p>
                        <c:if test="${not empty errors.password}">
                            <span class="lu-error-text"><c:out value="${errors.password}"/></span>
                        </c:if>
                    </div>

                    <div class="lu-field">
                        <label for="reg-confirm">Xác nhận mật khẩu</label>
                        <div class="lu-inputwrap ${not empty errors.confirmPassword ? 'lu-invalid' : ''}">
                            <input id="reg-confirm" type="password" name="confirmPassword"
                                   required autocomplete="new-password">
                        </div>
                        <c:if test="${not empty errors.confirmPassword}">
                            <span class="lu-error-text"><c:out value="${errors.confirmPassword}"/></span>
                        </c:if>
                    </div>

                    <button class="lu-btn lu-primary" type="submit">Tạo tài khoản</button>
                </form>

                <div class="lu-auth-switch">
                    <span class="lu-muted">Đã có tài khoản?</span>
                    <a class="lu-link" href="<c:url value='/auth/login'/>">Đăng nhập</a>
                </div>
            </div>
        </div>
    </section>
</t:layout>
