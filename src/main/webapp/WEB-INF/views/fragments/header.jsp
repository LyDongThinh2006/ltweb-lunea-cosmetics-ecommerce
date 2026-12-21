<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<header class="site-header" id="site-header">
    <div class="container header-top">
        <div class="header-start">
            <button
                type="button"
                class="icon-btn menu-toggle"
                data-nav-toggle
                aria-expanded="false"
                aria-controls="mobile-nav"
                aria-label="Mở menu điều hướng"
            >
                <svg width="22" height="22" viewBox="0 0 24 24" fill="none" aria-hidden="true">
                    <path d="M4 7h16M4 12h16M4 17h16" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/>
                </svg>
            </button>
            <a class="brand-logo" href="<c:url value='/home'/>" aria-label="Trang chủ LUNEA">
                <span class="brand-mark" aria-hidden="true">
                    <svg width="22" height="22" viewBox="0 0 24 24" fill="currentColor">
                        <path d="M19.5 14.7A8.5 8.5 0 0 1 9.3 4.5a.75.75 0 0 0-.96-.9A9.5 9.5 0 1 0 20.4 15.66a.75.75 0 0 0-.9-.96Z"/>
                    </svg>
                </span>
                <span class="brand-wordmark">LUNEA</span>
            </a>
        </div>

        <form class="header-search" method="get" action="<c:url value='/products'/>" role="search">
            <label class="sr-only" for="header-search-input">Tìm kiếm sản phẩm</label>
            <span class="search-icon" aria-hidden="true">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none">
                    <circle cx="11" cy="11" r="7" stroke="currentColor" stroke-width="1.8"/>
                    <path d="m20 20-3.5-3.5" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/>
                </svg>
            </span>
            <input
                id="header-search-input"
                type="search"
                name="keyword"
                value="${fn:escapeXml(param.keyword)}"
                placeholder="Tìm serum, kem chống nắng, son môi..."
                maxlength="120"
            >
            <button type="submit" class="search-submit">Tìm</button>
        </form>

        <div class="header-actions">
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
                <c:if test="${not empty sessionScope.guestCart}">
                    <span class="cart-badge" id="cart-count"><c:out value="${fn:length(sessionScope.guestCart)}"/></span>
                </c:if>
            </a>

            <c:choose>
                <c:when test="${empty sessionScope.user}">
                    <div class="auth-actions">
                        <a class="btn btn-ghost btn-sm" href="<c:url value='/auth/login'/>">Đăng nhập</a>
                        <a class="btn btn-primary btn-sm" href="<c:url value='/auth/register'/>">Đăng ký</a>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="account-menu" data-dropdown>
                        <button
                            type="button"
                            class="account-trigger"
                            data-dropdown-toggle
                            aria-label="Tài khoản"
                            aria-expanded="false"
                            aria-haspopup="true"
                        >
                            <span class="account-avatar" aria-hidden="true">
                                <svg width="18" height="18" viewBox="0 0 24 24" fill="none">
                                    <circle cx="12" cy="8" r="3.5" stroke="currentColor" stroke-width="1.7"/>
                                    <path d="M5 19.5c1.3-3.2 4-4.7 7-4.7s5.7 1.5 7 4.7" stroke="currentColor" stroke-width="1.7" stroke-linecap="round"/>
                                </svg>
                            </span>
                            <span class="account-name"><c:out value="${sessionScope.user.fullName}"/></span>
                        </button>
                        <div class="account-dropdown" data-dropdown-menu hidden>
                            <c:choose>
                                <c:when test="${sessionScope.user.customer}">
                                    <a class="dropdown-item" href="<c:url value='/account/profile'/>">Hồ sơ của tôi</a>
                                    <a class="dropdown-item" href="<c:url value='/account/addresses'/>">Sổ địa chỉ</a>
                                    <a class="dropdown-item" href="<c:url value='/account/orders'/>">Đơn hàng của tôi</a>
                                    <a class="dropdown-item" href="<c:url value='/account/wishlist'/>">Danh sách yêu thích</a>
                                </c:when>
                                <c:otherwise>
                                    <a class="dropdown-item" href="<c:url value='/admin/dashboard'/>">Trang quản trị</a>
                                    <a class="dropdown-item" href="<c:url value='/admin/products'/>">Quản lý sản phẩm</a>
                                    <c:if test="${sessionScope.user.role == 'ADMIN' or sessionScope.user.role == 'SALES'}">
                                        <a class="dropdown-item" href="<c:url value='/admin/orders'/>">Quản lý đơn hàng</a>
                                    </c:if>
                                </c:otherwise>
                            </c:choose>
                            <hr class="dropdown-divider">
                            <form method="post" action="<c:url value='/auth/logout'/>">
                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                <button type="submit" class="dropdown-item dropdown-item-danger">Đăng xuất</button>
                            </form>
                        </div>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

    <nav class="header-nav" aria-label="Danh mục chính">
        <div class="container nav-list">
            <a class="nav-link ${activeNav == 'home' ? 'is-active' : ''}" href="<c:url value='/home'/>">Trang chủ</a>
            <a class="nav-link ${activeNav == 'products' ? 'is-active' : ''}" href="<c:url value='/products'/>">Tất cả sản phẩm</a>
            <a class="nav-link" href="<c:url value='/products'><c:param name='sort' value='newest'/></c:url>">Mới ra mắt</a>
            <a class="nav-link" href="<c:url value='/products'><c:param name='sort' value='price_asc'/></c:url>">Giá dịu nhẹ</a>
            <a class="nav-link" href="<c:url value='/home#skin-types'/>">Theo loại da</a>
            <a class="nav-link" href="<c:url value='/cart'/>">Giỏ hàng</a>
            <c:if test="${not empty sessionScope.user and not sessionScope.user.customer}">
                <a class="nav-link nav-link-admin ${activeNav == 'admin' ? 'is-active' : ''}" href="<c:url value='/admin/dashboard'/>">Quản trị</a>
            </c:if>
        </div>
    </nav>

    <div class="mobile-nav" id="mobile-nav" hidden>
        <div class="container mobile-nav-inner">
            <form class="mobile-search" method="get" action="<c:url value='/products'/>" role="search">
                <label class="sr-only" for="mobile-search-input">Tìm kiếm sản phẩm</label>
                <input
                    id="mobile-search-input"
                    type="search"
                    name="keyword"
                    value="${fn:escapeXml(param.keyword)}"
                    placeholder="Tìm kiếm sản phẩm..."
                    maxlength="120"
                >
                <button type="submit" class="btn btn-primary btn-sm">Tìm</button>
            </form>
            <nav class="mobile-links" aria-label="Điều hướng di động">
                <a href="<c:url value='/home'/>">Trang chủ</a>
                <a href="<c:url value='/products'/>">Tất cả sản phẩm</a>
                <a href="<c:url value='/products'><c:param name='sort' value='newest'/></c:url>">Mới ra mắt</a>
                <a href="<c:url value='/home#skin-types'/>">Theo loại da</a>
                <a href="<c:url value='/cart'/>">Giỏ hàng</a>
                <a href="<c:url value='/account/wishlist'/>">Danh sách yêu thích</a>
            </nav>
            <c:if test="${empty sessionScope.user}">
                <div class="mobile-auth">
                    <a class="btn btn-outline" href="<c:url value='/auth/login'/>">Đăng nhập</a>
                    <a class="btn btn-primary" href="<c:url value='/auth/register'/>">Đăng ký</a>
                </div>
            </c:if>
        </div>
    </div>
</header>
