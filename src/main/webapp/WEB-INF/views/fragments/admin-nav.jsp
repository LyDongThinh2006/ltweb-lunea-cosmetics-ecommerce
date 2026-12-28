<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="role" value="${sessionScope.user.role}"/>
<aside class="admin-sidebar">
    <details data-admin-menu open>
        <summary>Menu quản trị</summary>
        <div class="admin-sidebar-header">
            <a class="admin-workspace-logo" href="<c:url value='/admin/dashboard'/>" aria-label="LUNEA Workspace">
                <t:storefront-icon name="moon" size="34"/>
                <span>LUNEA<small>WORKSPACE</small></span>
            </a>
        </div>

        <nav class="admin-nav" aria-label="Điều hướng quản trị">
            <a class="admin-nav-link ${activeNav eq 'dashboard' ? 'is-active' : ''}"
               ${activeNav eq 'dashboard' ? 'aria-current="page"' : ''} href="<c:url value='/admin/dashboard'/>">Tổng quan</a>

            <c:if test="${role == 'ADMIN' or role == 'SALES'}">
                <a class="admin-nav-link ${activeNav eq 'statistics' ? 'is-active' : ''}"
                   ${activeNav eq 'statistics' ? 'aria-current="page"' : ''} href="<c:url value='/admin/statistics'/>"><t:statistics-icon name="chart" size="15"/> Thống kê</a>
                <p class="admin-nav-group">Hàng hóa</p>
                <a class="admin-nav-link ${activeNav == 'brands' ? 'is-active' : ''}"
                   ${activeNav eq 'brands' ? 'aria-current="page"' : ''} href="<c:url value='/admin/brands'/>">Thương hiệu</a>

                <a class="admin-nav-link ${activeNav eq 'products' ? 'is-active' : ''}"
                   ${activeNav eq 'products' ? 'aria-current="page"' : ''} href="<c:url value='/admin/products'/>">Sản phẩm</a>
                <a class="admin-nav-link ${activeNav eq 'categories' ? 'is-active' : ''}"
                   ${activeNav eq 'categories' ? 'aria-current="page"' : ''} href="<c:url value='/admin/categories'/>">Danh mục</a>
                <a class="admin-nav-link ${activeNav eq 'attributes' ? 'is-active' : ''}"
                   ${activeNav eq 'attributes' ? 'aria-current="page"' : ''} href="<c:url value='/admin/attributes'/>">Thuộc tính</a>
                <a class="admin-nav-link ${activeNav eq 'skin-types' ? 'is-active' : ''}"
                   ${activeNav eq 'skin-types' ? 'aria-current="page"' : ''} href="<c:url value='/admin/skin-types'/>">Loại da</a>
                <a class="admin-nav-link ${activeNav eq 'reviews' ? 'is-active' : ''}"
                   ${activeNav eq 'reviews' ? 'aria-current="page"' : ''} href="<c:url value='/admin/reviews'/>">Đánh giá</a>

                <p class="admin-nav-group">Bán hàng</p>
                <a class="admin-nav-link ${activeNav == 'orders' ? 'is-active' : ''}"
                   ${activeNav eq 'orders' ? 'aria-current="page"' : ''} href="<c:url value='/admin/orders'/>">Đơn hàng</a>
                <a class="admin-nav-link ${activeNav == 'payments' ? 'is-active' : ''}"
                   ${activeNav eq 'payments' ? 'aria-current="page"' : ''} href="<c:url value='/admin/payments'/>">Thanh toán</a>
            </c:if>

            <c:if test="${role == 'ADMIN' or role == 'WAREHOUSE'}">
                <p class="admin-nav-group">Kho hàng</p>
                <a class="admin-nav-link ${activeNav eq 'inventory' ? 'is-active' : ''}"
                   ${activeNav eq 'inventory' ? 'aria-current="page"' : ''} href="<c:url value='/admin/inventory'/>">Tồn kho</a>
                <a class="admin-nav-link ${activeNav eq 'purchases' ? 'is-active' : ''}"
                   ${activeNav eq 'purchases' ? 'aria-current="page"' : ''} href="<c:url value='/admin/purchases'/>">Phiếu nhập</a>
                <a class="admin-nav-link ${activeNav eq 'suppliers' ? 'is-active' : ''}"
                   ${activeNav eq 'suppliers' ? 'aria-current="page"' : ''} href="<c:url value='/admin/suppliers'/>">Nhà cung cấp</a>
            </c:if>

            <c:if test="${role == 'ADMIN'}">
                <p class="admin-nav-group">Cấu hình bán hàng</p>
                <a class="admin-nav-link ${activeNav eq 'coupons' ? 'is-active' : ''}"
                   ${activeNav eq 'coupons' ? 'aria-current="page"' : ''} href="<c:url value='/admin/coupons'/>">Mã giảm giá</a>
                <a class="admin-nav-link ${activeNav eq 'shipping' ? 'is-active' : ''}"
                   ${activeNav eq 'shipping' ? 'aria-current="page"' : ''} href="<c:url value='/admin/shipping'/>">Vận chuyển</a>

                <p class="admin-nav-group">Nhân sự &amp; Khách hàng</p>
                <a class="admin-nav-link ${activeNav == 'employees' ? 'is-active' : ''}"
                   ${activeNav eq 'employees' ? 'aria-current="page"' : ''} href="<c:url value='/admin/employees'/>">Nhân viên</a>
                <a class="admin-nav-link ${activeNav == 'customers' ? 'is-active' : ''}"
                   ${activeNav eq 'customers' ? 'aria-current="page"' : ''} href="<c:url value='/admin/customers'/>">Khách hàng</a>
            </c:if>
        </nav>
    </details>
</aside>
