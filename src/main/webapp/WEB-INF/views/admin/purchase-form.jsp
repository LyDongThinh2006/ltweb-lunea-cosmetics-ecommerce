<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="title" value="${empty purchase ? 'Tạo phiếu nhập hàng' : 'Sửa phiếu nhập nháp'}"/>
<c:set var="formAction" value="${empty purchase ? '/admin/purchases/create' : '/admin/purchases/update'}"/>
<c:set var="submitted" value="${pageContext.request.method eq 'POST'}"/>
<c:set var="rowCount" value="${empty purchase ? 1 : purchase.itemCount}"/>
<c:if test="${submitted}">
    <c:set var="rowCount" value="${empty paramValues.variantId ? 1 : fn:length(paramValues.variantId)}"/>
    <c:if test="${param.rowAction eq 'add'}">
        <c:set var="rowCount" value="${rowCount + 1}"/>
    </c:if>
</c:if>
<c:set var="visibleRows" value="${empty removedRow ? rowCount : rowCount - 1}"/>
<t:layout title="${title}" admin="true" activeNav="purchases" extraCss="/assets/css/admin-operations.css">
    <div class="page-toolbar">
        <div>
            <p class="eyebrow">KHO HÀNG · PHIẾU NHẬP</p>
            <h1 id="purchase-form-title"><c:out value="${title}"/></h1>
        </div>
        <a class="btn btn-outline" href="<c:url value='/admin/purchases'/>">&larr; Quay lại danh sách</a>
    </div>

    <c:if test="${not empty errors}">
        <div class="alert alert-danger" role="alert">
            <c:forEach var="entry" items="${errors}">
                <span><c:out value="${entry.value}"/></span>
            </c:forEach>
        </div>
    </c:if>

    <section class="form-card" aria-labelledby="purchase-form-title">
        <form method="post" action="<c:url value='${formAction}'/>" data-submit-once novalidate>
            <button type="submit" hidden>Lưu phiếu nháp</button>
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <c:if test="${not empty purchase}">
                <input type="hidden" name="id" value="${purchase.id}">
                <input type="hidden" name="version" value="${fn:escapeXml(submitted ? param.version : purchase.version)}">
            </c:if>

            <div class="form-group">
                <label class="form-label" for="po-supplier">
                    Nhà cung cấp <span class="form-required">*</span>
                </label>
                <select id="po-supplier" name="supplierId" class="form-control" required>
                    <option value="">-- Chọn nhà cung cấp --</option>
                    <c:forEach var="s" items="${suppliers}">
                        <option value="${s.id}" ${(submitted ? param.supplierId : purchase.supplierId) eq s.id.toString() ? 'selected' : ''}>
                            <c:out value="${s.name}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>

            <h2 id="purchase-items-heading">Danh sách hàng nhập</h2>
            <div class="table-wrap">
                <table class="data-table purchase-items" aria-labelledby="purchase-items-heading">
                    <thead>
                        <tr>
                            <th scope="col">Biến thể sản phẩm</th>
                            <th scope="col">Số lượng</th>
                            <th scope="col">Đơn giá nhập (VNĐ)</th>
                            <th scope="col">Thao tác</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="index" begin="0" end="${rowCount - 1}">
                            <c:if test="${empty removedRow or removedRow ne index}">
                                <c:set var="item" value="${empty purchase or submitted ? null : purchase.items[index]}"/>
                                <c:set var="hasInput" value="${submitted and index lt fn:length(paramValues.variantId)}"/>
                                <c:set var="variantId" value="${hasInput ? paramValues.variantId[index] : item.variantId}"/>
                                <c:set var="quantity" value="${hasInput ? paramValues.quantity[index] : (empty item ? 1 : item.quantity)}"/>
                                <c:set var="unitCost" value="${hasInput ? paramValues.unitCost[index] : (empty item ? 0 : item.unitCost)}"/>
                                <tr class="po-item-row">
                                    <td>
                                        <label for="purchase-variant-${index}">Biến thể sản phẩm</label>
                                        <select id="purchase-variant-${index}" name="variantId" class="form-control" required>
                                            <option value="">-- Chọn biến thể --</option>
                                            <c:forEach var="variant" items="${variants}">
                                                <c:set var="selected" value="${variantId eq variant.id.toString()}"/>
                                                <option value="${variant.id}" ${selected ? 'selected' : ''}>
                                                    <c:out value="${variant.label}"/>
                                                </option>
                                            </c:forEach>
                                        </select>
                                    </td>
                                    <td>
                                        <label for="purchase-quantity-${index}">Số lượng</label>
                                        <input id="purchase-quantity-${index}" type="number" name="quantity" min="1"
                                               value="${fn:escapeXml(quantity)}" class="form-control" required>
                                    </td>
                                    <td>
                                        <label for="purchase-cost-${index}">Đơn giá nhập (VNĐ)</label>
                                        <input id="purchase-cost-${index}" type="number" name="unitCost" min="0"
                                               max="9999999999999" step="1" value="${fn:escapeXml(unitCost)}"
                                               class="form-control" required>
                                    </td>
                                    <td>
                                        <button type="submit" class="btn btn-outline btn-sm" name="rowAction"
                                                value="${index}" ${visibleRows eq 1 ? 'disabled' : ''}>Xóa dòng</button>
                                    </td>
                                </tr>
                            </c:if>
                        </c:forEach>
                    </tbody>
                </table>
            </div>

            <div class="form-actions purchase-actions">
                <button type="submit" class="btn btn-outline" name="rowAction" value="add">+ Thêm dòng</button>
                <button type="submit" class="btn btn-primary">${empty purchase ? 'Tạo phiếu nháp' : 'Lưu phiếu nháp'}</button>
                <a class="btn btn-outline" href="<c:url value='/admin/purchases'/>">Hủy</a>
            </div>
        </form>
    </section>

</t:layout>
