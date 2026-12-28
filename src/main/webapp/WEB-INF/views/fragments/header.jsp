<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:choose>
<c:when test="${not adminLayout}">
    <%@ include file="storefront-header.jspf" %>
</c:when>
<c:otherwise>
<header class="site-header admin-topbar" id="site-header">
    <div class="header-top">
        <nav class="admin-breadcrumb" aria-label="Đường dẫn quản trị">
            <a href="<c:url value='/admin/dashboard'/>">Quản trị LUNEA</a>
            <span aria-hidden="true">/</span>
            <strong aria-current="page"><c:out value="${param.workspaceTitle}"/></strong>
        </nav>

        <div class="header-actions">
            <a class="btn btn-ghost btn-sm" href="<c:url value='/home'/>">Về cửa hàng</a>
            <c:choose>
                <c:when test="${empty sessionScope.user}">
                    <div class="auth-actions">
                        <a class="btn btn-ghost btn-sm" href="<c:url value='/auth/login'/>">Đăng nhập</a>
                        <a class="btn btn-primary btn-sm" href="<c:url value='/auth/register'/>">Đăng ký</a>
                    </div>
                </c:when>
                <c:otherwise>
                    <details class="account-menu" data-account-menu>
                        <summary class="account-trigger" aria-label="Tài khoản">
                            <span class="account-avatar" aria-hidden="true">
                                <svg width="18" height="18" viewBox="0 0 24 24" fill="none">
                                    <circle cx="12" cy="8" r="3.5" stroke="currentColor" stroke-width="1.7"/>
                                    <path d="M5 19.5c1.3-3.2 4-4.7 7-4.7s5.7 1.5 7 4.7" stroke="currentColor" stroke-width="1.7" stroke-linecap="round"/>
                                </svg>
                            </span>
                            <span class="account-name"><c:out value="${sessionScope.user.fullName}"/></span>
                        </summary>
                        <div class="account-dropdown">
                            <c:if test="${sessionScope.user.customer}">
                                    <a class="dropdown-item" href="<c:url value='/account/profile'/>">Hồ sơ của tôi</a>
                                    <a class="dropdown-item" href="<c:url value='/account/addresses'/>">Sổ địa chỉ</a>
                                    <a class="dropdown-item" href="<c:url value='/account/orders'/>">Đơn hàng của tôi</a>
                                    <a class="dropdown-item" href="<c:url value='/account/wishlist'/>">Danh sách yêu thích</a>
                            </c:if>
                            <form method="post" action="<c:url value='/auth/logout'/>">
                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                <button type="submit" class="dropdown-item dropdown-item-danger">Đăng xuất</button>
                            </form>
                        </div>
                    </details>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

</header>
</c:otherwise>
</c:choose>
