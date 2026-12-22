<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="staffRole" value="${sessionScope.user.role}"/>
<c:set var="canManageSales" value="${staffRole eq 'ADMIN' or staffRole eq 'SALES'}"/>
<c:set var="canShop" value="${empty sessionScope.user or sessionScope.user.customer}"/>
<header class="site-header" id="site-header">
    <div class="container header-top">
        <div class="header-start">
            <c:if test="${not adminLayout}">
                <button
                    type="button"
                    class="icon-btn menu-toggle"
                    data-nav-toggle
                    aria-expanded="false"
                    aria-controls="mobile-nav"
                    aria-label="Menu cửa hàng"
                    hidden
                >
                    <svg width="22" height="22" viewBox="0 0 24 24" fill="none" aria-hidden="true">
                        <path d="M4 7h16M4 12h16M4 17h16" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/>
                    </svg>
                </button>
            </c:if>
            <a class="brand-logo" href="<c:url value='/home'/>" aria-label="Trang chủ LUNEA">
                <span class="brand-mark" aria-hidden="true">
                    <svg width="22" height="22" viewBox="0 0 24 24" fill="currentColor">
                        <path d="M19.5 14.7A8.5 8.5 0 0 1 9.3 4.5a.75.75 0 0 0-.96-.9A9.5 9.5 0 1 0 20.4 15.66a.75.75 0 0 0-.9-.96Z"/>
                    </svg>
                </span>
                <span class="brand-wordmark">LUNEA</span>
            </a>
        </div>

        <div class="header-actions">
            <c:if test="${canShop and not adminLayout}">
                <a class="icon-btn" href="<c:url value='/account/wishlist'/>" aria-label="Danh sách yêu thích" title="Yêu thích">
                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" aria-hidden="true">
                        <path d="M12 20.25s-7-4.53-9.1-8.57C1.45 8.9 3.05 5.5 6.4 5.5c1.9 0 3.45 1.05 4.25 2.45.45.78 1.25.78 1.7 0 .8-1.4 2.35-2.45 4.25-2.45 3.35 0 4.95 3.4 3.5 6.18-2.1 4.04-8.1 8.57-8.1 8.57Z" stroke="currentColor" stroke-width="1.7" stroke-linejoin="round"/>
                    </svg>
                </a>

                <a class="icon-btn cart-btn" href="<c:url value='/cart'/>" aria-label="Giỏ hàng" title="Giỏ hàng">
                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" aria-hidden="true">
                        <path d="M6.5 8h11l-1 11.5a1.5 1.5 0 0 1-1.5 1.37H9a1.5 1.5 0 0 1-1.5-1.37L6.5 8Z" stroke="currentColor" stroke-width="1.7" stroke-linejoin="round"/>
                        <path d="M9 8V6a3 3 0 0 1 6 0v2" stroke="currentColor" stroke-width="1.7" stroke-linecap="round"/>
                    </svg>
                    <c:if test="${cartQuantity gt 0}">
                        <span class="cart-badge" id="cart-count"><c:out value="${cartQuantity}"/></span>
                    </c:if>
                </a>
            </c:if>
            <c:if test="${adminLayout}">
                <a class="btn btn-ghost btn-sm" href="<c:url value='/home'/>">Về cửa hàng</a>
            </c:if>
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

    <c:if test="${not adminLayout}">
        <nav class="header-nav" id="mobile-nav" aria-label="Điều hướng cửa hàng">
            <div class="container nav-list">
                <a class="nav-link ${activeNav eq 'home' ? 'is-active' : ''}"
                   ${activeNav eq 'home' ? 'aria-current="page"' : ''} href="<c:url value='/home'/>">Trang chủ</a>
                <a class="nav-link ${activeNav eq 'products' ? 'is-active' : ''}"
                   href="<c:url value='/products'/>">Sản phẩm</a>
                <a class="nav-link" href="<c:url value='/home#skin-types'/>">Theo loại da</a>
                <c:if test="${canShop}">
                    <a class="nav-link" href="<c:url value='/cart'/>">Giỏ hàng</a>
                    <a class="nav-link" href="<c:url value='/account/wishlist'/>">Yêu thích</a>
                </c:if>
                <c:if test="${canManageSales}">
                    <a class="nav-link nav-link-admin" href="<c:url value='/admin/orders'/>">Quản trị</a>
                </c:if>
                <form class="catalog-search" method="get" action="<c:url value='/products'/>" role="search">
                    <label class="sr-only" for="header-keyword">Tìm sản phẩm hoặc thương hiệu</label>
                    <input class="form-control" type="search" id="header-keyword" name="keyword"
                           maxlength="120" placeholder="Tìm sản phẩm" value="<c:out value='${param.keyword}'/>">
                    <button class="btn btn-primary btn-sm" type="submit">Tìm</button>
                </form>
                <c:if test="${empty sessionScope.user}">
                    <div class="mobile-auth">
                        <a class="btn btn-outline" href="<c:url value='/auth/login'/>">Đăng nhập</a>
                        <a class="btn btn-primary" href="<c:url value='/auth/register'/>">Đăng ký</a>
                    </div>
                </c:if>
            </div>
        </nav>
    </c:if>
</header>
