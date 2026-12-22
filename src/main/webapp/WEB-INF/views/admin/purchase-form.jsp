<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Tạo phiếu nhập hàng" admin="true" activeNav="purchases">
    <div class="page-toolbar">
        <div>
            <p class="eyebrow">KHO HÀNG · PHIẾU NHẬP</p>
            <h1 id="purchase-form-title">Tạo phiếu nhập hàng</h1>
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
        <form method="post" action="<c:url value='/admin/purchases/create'/>" data-submit-once novalidate>
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

            <div class="form-group">
                <label class="form-label" for="po-supplier">
                    Nhà cung cấp <span class="form-required">*</span>
                </label>
                <select id="po-supplier" name="supplierId" class="form-control" required>
                    <option value="">-- Chọn nhà cung cấp --</option>
                    <c:forEach var="s" items="${suppliers}">
                        <option value="${s.id}" ${param.supplierId == s.id ? 'selected' : ''}>
                            <c:out value="${s.name}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>

            <h2 style="margin-top: 1.25rem;">Danh sách hàng nhập</h2>
            <div class="table-wrap">
                <table class="data-table" id="po-items-table">
                    <thead>
                        <tr>
                            <th scope="col">Biến thể sản phẩm</th>
                            <th scope="col">Số lượng</th>
                            <th scope="col">Đơn giá nhập (VNĐ)</th>
                            <th scope="col"></th>
                        </tr>
                    </thead>
                    <tbody id="po-items-body">
                        <tr class="po-item-row">
                            <td>
                                <select name="variantId" class="form-control" required>
                                    <option value="">-- Chọn biến thể --</option>
                                    <c:forEach var="v" items="${variants}">
                                        <option value="${v.id}"><c:out value="${v.label}"/></option>
                                    </c:forEach>
                                </select>
                            </td>
                            <td>
                                <input type="number" name="quantity" min="1" value="1" class="form-control" required>
                            </td>
                            <td>
                                <input type="number" name="unitCost" min="0" step="1000" value="0" class="form-control" required>
                            </td>
                            <td>
                                <button type="button" class="btn btn-outline btn-sm" onclick="removePurchaseRow(this)">Xóa</button>
                            </td>
                        </tr>
                    </tbody>
                </table>
            </div>

            <div class="form-actions" style="margin-top: 1rem;">
                <button type="button" class="btn btn-outline" onclick="addPurchaseRow()">+ Thêm dòng</button>
                <button type="submit" class="btn btn-primary">Tạo phiếu nháp</button>
                <a class="btn btn-outline" href="<c:url value='/admin/purchases'/>">Hủy</a>
            </div>
        </form>
    </section>

    <script>
        function addPurchaseRow() {
            const tbody = document.getElementById('po-items-body');
            const first = tbody.querySelector('.po-item-row');
            const clone = first.cloneNode(true);
            clone.querySelector('select').selectedIndex = 0;
            const inputs = clone.querySelectorAll('input');
            inputs[0].value = '1';
            inputs[1].value = '0';
            tbody.appendChild(clone);
        }
        function removePurchaseRow(btn) {
            const tbody = document.getElementById('po-items-body');
            if (tbody.querySelectorAll('.po-item-row').length > 1) {
                btn.closest('.po-item-row').remove();
            }
        }
    </script>
</t:layout>
