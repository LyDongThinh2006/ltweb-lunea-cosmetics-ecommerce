<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Chi tiết phiếu nhập ${purchase.orderCode}" admin="true" activeNav="purchases">
    <div class="page-toolbar">
        <div>
            <p class="eyebrow">KHO HÀNG · PHIẾU NHẬP</p>
            <h1>Phiếu nhập <code><c:out value="${purchase.orderCode}"/></code></h1>
        </div>
        <a class="btn btn-outline" href="<c:url value='/admin/purchases'/>">&larr; Quay lại danh sách</a>
    </div>

    <section class="form-card" style="margin-bottom: 1.5rem;">
        <div class="form-grid">
            <div><strong>Nhà cung cấp:</strong> <c:out value="${purchase.supplierName}"/></div>
            <div><strong>Người tạo:</strong> <c:out value="${purchase.createdByName}"/></div>
            <div><strong>Ngày lập:</strong> <c:out value="${purchase.createdAtLabel}"/></div>
            <div>
                <strong>Trạng thái:</strong>
                <span class="badge ${purchase.status == 'RECEIVED' ? 'badge-success' : (purchase.status == 'CANCELED' ? 'badge-danger' : '')}">
                    <c:out value="${purchase.status.label}"/>
                </span>
            </div>
            <div>
                <strong>Tổng giá trị:</strong>
                <fmt:formatNumber value="${purchase.totalCost}" pattern="#,##0"/> đ
            </div>
        </div>

        <div class="table-actions" style="margin-top: 1rem;">
            <c:if test="${purchase.status == 'DRAFT'}">
                <c:url var="editUrl" value="/admin/purchases/edit"><c:param name="id" value="${purchase.id}"/></c:url>
                <a class="btn btn-outline" href="${editUrl}">Sửa phiếu nháp</a>
                <form method="post" action="<c:url value='/admin/purchases/order'/>" data-submit-once>
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                    <input type="hidden" name="id" value="${purchase.id}">
                    <button type="submit" class="btn btn-primary">Đặt hàng (ORDERED)</button>
                </form>
            </c:if>
            <c:if test="${purchase.status == 'ORDERED'}">
                <form method="post" action="<c:url value='/admin/purchases/receive'/>"
                      data-confirm="Xác nhận đã nhận đủ hàng? Tồn kho sẽ được cộng ngay." data-submit-once>
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                    <input type="hidden" name="id" value="${purchase.id}">
                    <button type="submit" class="btn btn-primary">Nhận hàng &amp; Cộng kho (RECEIVED)</button>
                </form>
            </c:if>
            <c:if test="${purchase.status == 'DRAFT' or purchase.status == 'ORDERED'}">
                <form method="post" action="<c:url value='/admin/purchases/cancel'/>"
                      data-confirm="Bạn chắc chắn muốn hủy phiếu nhập này?" data-submit-once>
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                    <input type="hidden" name="id" value="${purchase.id}">
                    <button type="submit" class="btn btn-danger">Hủy phiếu</button>
                </form>
            </c:if>
        </div>
    </section>

    <div class="table-wrap">
        <table class="data-table responsive-data-table">
            <thead>
                <tr>
                    <th scope="col">SKU</th>
                    <th scope="col">Sản phẩm</th>
                    <th scope="col">Biến thể</th>
                    <th scope="col">Số lượng</th>
                    <th scope="col">Đơn giá nhập</th>
                    <th scope="col">Thành tiền</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="item" items="${purchase.items}">
                    <tr>
                        <td data-label="SKU"><code><c:out value="${item.sku}"/></code></td>
                        <td data-label="Sản phẩm"><c:out value="${item.productName}"/></td>
                        <td data-label="Biến thể"><c:out value="${item.variantName}"/></td>
                        <td data-label="Số lượng">${item.quantity}</td>
                        <td data-label="Đơn giá nhập"><fmt:formatNumber value="${item.unitCost}" pattern="#,##0"/> đ</td>
                        <td data-label="Thành tiền"><fmt:formatNumber value="${item.lineTotal}" pattern="#,##0"/> đ</td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</t:layout>
