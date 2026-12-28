<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="role" value="${sessionScope.user.role}"/>
<c:set var="canSell" value="${role eq 'ADMIN' or role eq 'SALES'}"/>
<c:set var="canManageStock" value="${role eq 'ADMIN' or role eq 'WAREHOUSE'}"/>
<c:url var="ordersUrl" value="/admin/orders"/>
<c:url var="lowStockUrl" value="/admin/inventory">
    <c:param name="lowStock" value="true"/>
</c:url>
<t:layout title="Tổng quan" admin="true" activeNav="dashboard" extraCss="/assets/css/admin-dashboard.css">
    <section class="operations-dashboard" aria-labelledby="dashboard-heading">
        <div class="dashboard-heading">
            <span class="storefront-kicker">OPERATIONS / OVERVIEW</span>
            <h1 id="dashboard-heading">Tổng quan</h1>
            <p>Theo dõi những hoạt động cần xử lý tại LUNEA.</p>
        </div>
        <div class="dashboard-intro">
            <div>
                <span class="storefront-kicker">LUNEA / OPERATIONS</span>
                <h2>Vận hành rõ ràng, chăm sóc từng chi tiết.</h2>
                <p>Vai trò hiện tại: <c:out value="${role}"/>.</p>
            </div>
            <span class="dashboard-moon" aria-hidden="true">
                <svg width="66" height="66" viewBox="0 0 100 100" fill="currentColor">
                    <path d="M50 12a38 38 0 1 0 33 57A32 32 0 0 1 59 13c-3-1-6-1-9-1Z"/>
                </svg>
            </span>
        </div>

        <dl class="dashboard-metrics">
            <c:if test="${canSell}">
                <div class="dashboard-metric">
                    <dt>Đơn cần xác nhận</dt>
                    <dd><c:out value="${dashboard.waitingConfirmationOrders}"/></dd>
                    <dd><small>Đơn đang chờ xác nhận</small></dd>
                    <dd><a class="dashboard-link" href="${ordersUrl}">Xem đơn hàng <t:storefront-icon name="arrow" size="14"/></a></dd>
                </div>
                <div class="dashboard-metric">
                    <dt>Đơn đang xử lý</dt>
                    <dd><c:out value="${dashboard.ordersInProgress}"/></dd>
                    <dd><small>Đang đóng gói hoặc giao</small></dd>
                    <dd><a class="dashboard-link" href="${ordersUrl}">Xem đơn hàng <t:storefront-icon name="arrow" size="14"/></a></dd>
                </div>
            </c:if>
            <c:if test="${canManageStock}">
                <div class="dashboard-metric">
                    <dt>Biến thể dưới ngưỡng</dt>
                    <dd><c:out value="${dashboard.lowStockItems.size()}"/></dd>
                    <dd><small>Số lượng tồn thấp hơn ngưỡng</small></dd>
                    <dd><a class="dashboard-link" href="${lowStockUrl}">Xem tồn kho <t:storefront-icon name="arrow" size="14"/></a></dd>
                </div>
            </c:if>
        </dl>

        <div class="dashboard-panels ${canSell and canManageStock ? 'is-split' : ''}">
            <c:if test="${canSell}">
                <section class="dashboard-panel" aria-labelledby="dashboard-orders">
                    <div class="dashboard-panel-heading">
                        <div>
                            <h2 id="dashboard-orders">Đơn hàng theo trạng thái</h2>
                            <p>Số đơn hàng theo từng trạng thái.</p>
                        </div>
                        <a class="dashboard-link" href="${ordersUrl}">Xem tất cả</a>
                    </div>
                    <c:choose>
                        <c:when test="${dashboard.totalOrders eq 0}">
                            <p class="empty-state">Chưa có đơn hàng.</p>
                        </c:when>
                        <c:otherwise>
                            <c:set var="largestCount" value="${1}"/>
                            <c:forEach var="count" items="${dashboard.orderCountsByStatus.values()}">
                                <c:if test="${count gt largestCount}">
                                    <c:set var="largestCount" value="${count}"/>
                                </c:if>
                            </c:forEach>
                            <ul class="dashboard-status-bars" role="list">
                                <c:forEach var="status" items="${orderStatuses}">
                                    <c:set var="count" value="${dashboard.orderCountsByStatus[status]}"/>
                                    <li>
                                        <span><c:out value="${status.label}"/></span>
                                        <span class="dashboard-status-track" aria-hidden="true">
                                            <span style="width: ${count / largestCount * 100}%"></span>
                                        </span>
                                        <strong><c:out value="${count}"/></strong>
                                    </li>
                                </c:forEach>
                            </ul>
                        </c:otherwise>
                    </c:choose>
                </section>
            </c:if>

            <c:if test="${canManageStock}">
                <section class="dashboard-panel" aria-labelledby="dashboard-stock">
                    <div class="dashboard-panel-heading">
                        <div>
                            <h2 id="dashboard-stock">Cần bổ sung hàng</h2>
                            <p>Số lượng tồn thấp hơn ngưỡng.</p>
                        </div>
                        <a class="dashboard-link" href="${lowStockUrl}">Tồn kho</a>
                    </div>
                    <c:choose>
                        <c:when test="${empty dashboard.lowStockItems}">
                            <p class="empty-state">Không có biến thể dưới ngưỡng tồn kho.</p>
                        </c:when>
                        <c:otherwise>
                            <div class="dashboard-stock-table-wrap">
                                <table class="dashboard-stock-table" aria-labelledby="dashboard-stock">
                                    <thead>
                                        <tr>
                                            <th scope="col">Sản phẩm</th>
                                            <th scope="col">SKU</th>
                                            <th scope="col">SL</th>
                                            <th scope="col">Ngưỡng</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach var="item" items="${dashboard.lowStockItems}" end="4">
                                            <tr>
                                                <td data-label="Sản phẩm">
                                                    <div>
                                                        <c:out value="${item.productName}"/>
                                                        <div class="dashboard-variant"><c:out value="${item.variantName}"/></div>
                                                    </div>
                                                </td>
                                                <td data-label="SKU"><c:out value="${item.sku}"/></td>
                                                <td data-label="SL" class="dashboard-stock-quantity"><c:out value="${item.quantity}"/></td>
                                                <td data-label="Ngưỡng"><c:out value="${item.minThreshold}"/></td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                            <c:if test="${dashboard.lowStockItems.size() gt 5}">
                                <p class="caption">Hiển thị 5 biến thể có tồn thấp nhất.</p>
                            </c:if>
                        </c:otherwise>
                    </c:choose>
                </section>
            </c:if>
        </div>

        <nav class="dashboard-panel" aria-labelledby="dashboard-shortcuts">
            <div class="dashboard-panel-heading">
                <div>
                    <h2 id="dashboard-shortcuts">Truy cập nhanh</h2>
                    <p>Các module được phép theo vai trò đang xem.</p>
                </div>
            </div>
            <ul class="dashboard-shortcuts" role="list">
                <c:if test="${canSell}">
                    <li><a href="<c:url value='/admin/products'/>">
                        <t:storefront-icon name="admin-catalog" size="18"/><span>Sản phẩm</span><t:storefront-icon name="arrow" size="14"/>
                    </a></li>
                    <li><a href="<c:url value='/admin/payments'/>">
                        <t:storefront-icon name="admin-sales" size="18"/><span>Thanh toán</span><t:storefront-icon name="arrow" size="14"/>
                    </a></li>
                </c:if>
                <c:if test="${canManageStock}">
                    <li><a href="<c:url value='/admin/suppliers'/>">
                        <t:storefront-icon name="admin-warehouse" size="18"/><span>Nhà cung cấp</span><t:storefront-icon name="arrow" size="14"/>
                    </a></li>
                    <li><a href="<c:url value='/admin/purchases'/>">
                        <t:storefront-icon name="admin-warehouse" size="18"/><span>Phiếu nhập</span><t:storefront-icon name="arrow" size="14"/>
                    </a></li>
                </c:if>
                <c:if test="${role eq 'ADMIN'}">
                    <li><a href="<c:url value='/admin/coupons'/>">
                        <t:storefront-icon name="admin-settings" size="18"/><span>Mã giảm giá</span><t:storefront-icon name="arrow" size="14"/>
                    </a></li>
                    <li><a href="<c:url value='/admin/shipping'/>">
                        <t:storefront-icon name="admin-settings" size="18"/><span>Vận chuyển</span><t:storefront-icon name="arrow" size="14"/>
                    </a></li>
                </c:if>
            </ul>
        </nav>
    </section>
</t:layout>
