<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Quản lý tồn kho" admin="true" activeNav="inventory" extraCss="/assets/css/admin-operations.css">
    <div class="page-toolbar">
        <div>
            <p class="eyebrow">KHO HÀNG</p>
            <h1 id="inventory-title">Quản lý tồn kho</h1>
        </div>
        <div class="table-actions">
            <a class="btn ${not lowStockOnly ? 'btn-primary' : 'btn-outline'}"
               href="<c:url value='/admin/inventory'/>">Tất cả</a>
            <a class="btn ${lowStockOnly ? 'btn-primary' : 'btn-outline'}"
               href="<c:url value='/admin/inventory?lowStock=true'/>">Sắp hết hàng</a>
        </div>
    </div>

    <c:if test="${not empty errors}">
        <div class="alert alert-danger" role="alert">
            <span>Không thể cập nhật tồn kho:</span>
            <c:forEach var="entry" items="${errors}">
                <span><c:out value="${entry.value}"/></span>
            </c:forEach>
        </div>
    </c:if>

    <c:choose>
        <c:when test="${empty inventories}">
            <section class="empty-state">
                <c:choose>
                    <c:when test="${pageNumber gt 1}"><h2>Trang này không có dữ liệu tồn kho</h2></c:when>
                    <c:when test="${lowStockOnly}"><h2>Không có sản phẩm dưới ngưỡng cảnh báo</h2></c:when>
                    <c:otherwise><h2>Chưa có dữ liệu tồn kho</h2></c:otherwise>
                </c:choose>
                <p class="text-secondary">Khi tạo biến thể sản phẩm mới, bản ghi tồn kho sẽ được khởi tạo tự động.</p>
            </section>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table class="data-table responsive-data-table" aria-labelledby="inventory-title">
                    <thead>
                        <tr>
                            <th scope="col">SKU</th>
                            <th scope="col">Sản phẩm</th>
                            <th scope="col">Biến thể</th>
                            <th scope="col">Trạng thái</th>
                            <th scope="col">Điều chỉnh tồn kho</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="item" items="${inventories}">
                            <tr>
                                <td data-label="SKU"><code><c:out value="${item.sku}"/></code></td>
                                <td data-label="Sản phẩm"><strong><c:out value="${item.productName}"/></strong></td>
                                <td data-label="Biến thể"><c:out value="${item.variantName}"/></td>
                                <td data-label="Trạng thái">
                                    <c:choose>
                                        <c:when test="${item.quantity eq 0}">
                                            <span class="badge badge-danger">Hết hàng</span>
                                        </c:when>
                                        <c:when test="${item.lowStock}">
                                            <span class="badge badge-danger">Dưới ngưỡng</span>
                                        </c:when>
                                        <c:when test="${item.quantity eq item.minThreshold}">
                                            <span class="badge">Bằng ngưỡng</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge badge-success">Đủ hàng</span>
                                        </c:otherwise>
                                    </c:choose>
                                    <p class="caption">Tồn <c:out value="${item.quantity}"/> · Ngưỡng <c:out value="${item.minThreshold}"/></p>
                                </td>
                                <td data-label="Điều chỉnh tồn kho">
                                    <form method="post" action="<c:url value='/admin/inventory/adjust'/>"
                                          class="inventory-adjust-form" data-submit-once>
                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="id" value="${item.id}">
                                        <input type="hidden" name="version" value="${item.version}">
                                        <input type="hidden" name="page" value="${pageNumber}">
                                        <input type="hidden" name="lowStock" value="${lowStockOnly}">
                                        <label for="inventory-quantity-${item.id}">Số lượng tồn mới</label>
                                        <input id="inventory-quantity-${item.id}" type="number" name="quantity" min="0"
                                               class="form-control" required
                                               value="${param.id eq item.id && not empty errors ? fn:escapeXml(param.quantity) : item.quantity}">
                                        <label for="inventory-threshold-${item.id}">Ngưỡng cảnh báo</label>
                                        <input id="inventory-threshold-${item.id}" type="number" name="minThreshold" min="0"
                                               class="form-control" required
                                               value="${param.id eq item.id && not empty errors ? fn:escapeXml(param.minThreshold) : item.minThreshold}">
                                        <label for="inventory-reason-${item.id}">Lý do điều chỉnh</label>
                                        <input id="inventory-reason-${item.id}" type="text" name="reason" maxlength="255"
                                               class="form-control" required
                                               value="${param.id eq item.id && not empty errors ? fn:escapeXml(param.reason) : ''}">
                                        <button type="submit" class="btn btn-primary btn-sm">Lưu</button>
                                    </form>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
    <t:admin-pagination path="/admin/inventory" lowStock="${lowStockOnly}"/>
</t:layout>
