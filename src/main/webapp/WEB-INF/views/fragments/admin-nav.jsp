<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="role" value="${empty sessionScope.user ? 'ADMIN' : sessionScope.user.role}"/>
<aside class="admin-sidebar" aria-label="Điều hướng quản trị">
    <div class="admin-sidebar-header">
        <p class="eyebrow">QUẢN TRỊ LUNEA</p>
        <p class="caption">Vai trò: <strong><c:out value="${empty sessionScope.user ? 'DEV' : sessionScope.user.role}"/></strong></p>
    </div>

    <nav class="admin-nav">
        <a class="admin-nav-link ${activeNav == 'dashboard' ? 'is-active' : ''}" href="<c:url value='/admin/dashboard'/>">Tổng quan</a>

        <c:if test="${role == 'ADMIN' or role == 'SALES'}">
            <p class="admin-nav-group">Hàng hóa</p>
            <a class="admin-nav-link ${activeNav == 'products' ? 'is-active' : ''}" href="<c:url value='/admin/products'/>">Sản phẩm &amp; Biến thể</a>
            <a class="admin-nav-link ${activeNav == 'categories' ? 'is-active' : ''}" href="<c:url value='/admin/categories'/>">Danh mục</a>
            <a class="admin-nav-link ${activeNav == 'brands' ? 'is-active' : ''}" href="<c:url value='/admin/brands'/>">Thương hiệu</a>
            <a class="admin-nav-link ${activeNav == 'attributes' ? 'is-active' : ''}" href="<c:url value='/admin/attributes'/>">Thuộc tính</a>
            <a class="admin-nav-link ${activeNav == 'skin-types' ? 'is-active' : ''}" href="<c:url value='/admin/skin-types'/>">Loại da</a>
            <a class="admin-nav-link ${activeNav == 'reviews' ? 'is-active' : ''}" href="<c:url value='/admin/reviews'/>">Đánh giá</a>

            <p class="admin-nav-group">Bán hàng</p>
            <a class="admin-nav-link ${activeNav == 'orders' ? 'is-active' : ''}" href="<c:url value='/admin/orders'/>">Đơn hàng</a>
            <a class="admin-nav-link ${activeNav == 'payments' ? 'is-active' : ''}" href="<c:url value='/admin/payments'/>">Thanh toán</a>
        </c:if>

        <c:if test="${role == 'ADMIN' or role == 'WAREHOUSE'}">
            <p class="admin-nav-group">Kho &amp; Nhập hàng</p>
            <a class="admin-nav-link ${activeNav == 'inventory' ? 'is-active' : ''}" href="<c:url value='/admin/inventory'/>">Tồn kho</a>
            <a class="admin-nav-link ${activeNav == 'purchases' ? 'is-active' : ''}" href="<c:url value='/admin/purchases'/>">Phiếu nhập</a>
            <a class="admin-nav-link ${activeNav == 'suppliers' ? 'is-active' : ''}" href="<c:url value='/admin/suppliers'/>">Nhà cung cấp</a>
        </c:if>

        <c:if test="${role == 'ADMIN'}">
            <p class="admin-nav-group">Cấu hình &amp; Nhân sự</p>
            <a class="admin-nav-link ${activeNav == 'coupons' ? 'is-active' : ''}" href="<c:url value='/admin/coupons'/>">Mã giảm giá</a>
            <a class="admin-nav-link ${activeNav == 'shipping' ? 'is-active' : ''}" href="<c:url value='/admin/shipping'/>">Vận chuyển</a>
            <a class="admin-nav-link ${activeNav == 'employees' ? 'is-active' : ''}" href="<c:url value='/admin/employees'/>">Nhân viên</a>
            <a class="admin-nav-link ${activeNav == 'customers' ? 'is-active' : ''}" href="<c:url value='/admin/customers'/>">Khách hàng</a>
        </c:if>
    </nav>
</aside>
