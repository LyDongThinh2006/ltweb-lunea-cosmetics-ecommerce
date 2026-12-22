<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="role" value="${sessionScope.user.role}"/>
<aside class="admin-sidebar">
    <details data-admin-menu open>
        <summary>Menu quản trị</summary>
        <div class="admin-sidebar-header">
            <p class="eyebrow">QUẢN TRỊ LUNEA</p>
            <c:if test="${not empty role}">
                <p class="caption">Vai trò: <strong><c:out value="${role}"/></strong></p>
            </c:if>
        </div>

        <nav class="admin-nav" aria-label="Điều hướng quản trị">
            <c:if test="${role == 'ADMIN' or role == 'SALES'}">
                <p class="admin-nav-group">Hàng hóa</p>
                <a class="admin-nav-link ${activeNav == 'brands' ? 'is-active' : ''}"
                   ${activeNav eq 'brands' ? 'aria-current="page"' : ''} href="<c:url value='/admin/brands'/>">Thương hiệu</a>

                <p class="admin-nav-group">Bán hàng</p>
                <a class="admin-nav-link ${activeNav == 'orders' ? 'is-active' : ''}"
                   ${activeNav eq 'orders' ? 'aria-current="page"' : ''} href="<c:url value='/admin/orders'/>">Đơn hàng</a>
                <a class="admin-nav-link ${activeNav == 'payments' ? 'is-active' : ''}"
                   ${activeNav eq 'payments' ? 'aria-current="page"' : ''} href="<c:url value='/admin/payments'/>">Thanh toán</a>
            </c:if>

        </nav>
    </details>
</aside>
