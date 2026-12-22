<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Quản lý tồn kho" admin="true" activeNav="inventory">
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
                <h2><c:out value="${lowStockOnly ? 'Không có sản phẩm dưới ngưỡng cảnh báo' : 'Chưa có dữ liệu tồn kho'}"/></h2>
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
                                        <c:when test="${item.lowStock}">
                                            <span class="badge badge-danger">Dưới ngưỡng (${item.quantity}/${item.minThreshold})</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge badge-success">Đủ hàng (${item.quantity}/${item.minThreshold})</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td data-label="Điều chỉnh tồn kho">
                                    <form method="post" action="<c:url value='/admin/inventory/adjust'/>"
                                          class="table-actions" data-submit-once>
                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="id" value="${item.id}">
                                        <input type="hidden" name="version" value="${item.version}">
                                        <input type="number" name="quantity" min="0" required
                                               class="form-control" style="width: 90px;"
                                               value="${param.id == item.id && param.quantity != null ? fn:escapeXml(param.quantity) : item.quantity}"
                                               aria-label="Số lượng tồn của ${fn:escapeXml(item.sku)}"
                                               title="Số lượng tồn">
                                        <input type="number" name="minThreshold" min="0" required
                                               class="form-control" style="width: 85px;"
                                               value="${param.id == item.id && param.minThreshold != null ? fn:escapeXml(param.minThreshold) : item.minThreshold}"
                                               aria-label="Ngưỡng cảnh báo của ${fn:escapeXml(item.sku)}"
                                               title="Ngưỡng cảnh báo">
                                        <input type="text" name="reason" required maxlength="255"
                                               class="form-control" style="min-width: 160px;"
                                               placeholder="Lý do điều chỉnh..."
                                               value="${param.id == item.id && param.reason != null ? fn:escapeXml(param.reason) : ''}"
                                               aria-label="Lý do điều chỉnh ${fn:escapeXml(item.sku)}">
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
</t:layout>
