<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Tổng quan quản trị" admin="true" activeNav="dashboard">
    <div class="page-toolbar">
        <div>
            <p class="eyebrow">BẢNG ĐIỀU KHIỂN</p>
            <h1>Tổng quan hệ thống (Tổng ${dashboard.totalOrders} đơn)</h1>
        </div>
    </div>

    <section aria-label="Thống kê đơn hàng theo trạng thái" style="margin-bottom: 1.5rem;">
        <h2>Đơn hàng theo trạng thái</h2>
        <div class="table-wrap">
            <table class="data-table">
                <thead>
                    <tr>
                        <th scope="col">Trạng thái</th>
                        <th scope="col">Số lượng đơn</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="status" items="${orderStatuses}">
                        <tr>
                            <td><span class="badge"><c:out value="${status}"/></span></td>
                            <td><strong>${dashboard.orderCountsByStatus[status]}</strong></td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </section>

    <section aria-label="Cảnh báo tồn kho thấp">
        <div class="page-toolbar">
            <h2>Hàng sắp hết (${dashboard.lowStockItems.size()})</h2>
            <c:if test="${sessionScope.user.role == 'ADMIN' or sessionScope.user.role == 'WAREHOUSE'}">
                <a class="btn btn-outline btn-sm" href="<c:url value='/admin/inventory?lowStock=true'/>">Quản lý tồn kho</a>
            </c:if>
        </div>

        <c:choose>
            <c:when test="${empty dashboard.lowStockItems}">
                <section class="empty-state">
                    <p class="text-secondary">Tất cả biến thể sản phẩm đều đang đạt mức tồn kho an toàn.</p>
                </section>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="data-table responsive-data-table">
                        <thead>
                            <tr>
                                <th scope="col">SKU</th>
                                <th scope="col">Sản phẩm</th>
                                <th scope="col">Biến thể</th>
                                <th scope="col">Tồn hiện tại</th>
                                <th scope="col">Ngưỡng cảnh báo</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="item" items="${dashboard.lowStockItems}">
                                <tr>
                                    <td data-label="SKU"><code><c:out value="${item.sku}"/></code></td>
                                    <td data-label="Sản phẩm"><strong><c:out value="${item.productName}"/></strong></td>
                                    <td data-label="Biến thể"><c:out value="${item.variantName}"/></td>
                                    <td data-label="Tồn hiện tại"><span class="badge badge-danger">${item.quantity}</span></td>
                                    <td data-label="Ngưỡng cảnh báo">${item.minThreshold}</td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</t:layout>
