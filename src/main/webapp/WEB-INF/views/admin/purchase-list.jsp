<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Quản lý phiếu nhập" admin="true" activeNav="purchases">
    <div class="page-toolbar">
        <div>
            <p class="eyebrow">KHO HÀNG</p>
            <h1 id="purchases-title">Phiếu nhập hàng</h1>
        </div>
        <a class="btn btn-primary" href="<c:url value='/admin/purchases/new'/>">+ Tạo phiếu nhập</a>
    </div>

    <c:choose>
        <c:when test="${empty purchases}">
            <section class="empty-state">
                <h2>${pageNumber gt 1 ? 'Trang này không có phiếu nhập' : 'Chưa có phiếu nhập nào'}</h2>
                <p class="text-secondary">Tạo phiếu nhập hàng từ nhà cung cấp để bổ sung tồn kho.</p>
                <a class="btn btn-primary" href="<c:url value='/admin/purchases/new'/>">Tạo phiếu nhập</a>
            </section>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table class="data-table responsive-data-table" aria-labelledby="purchases-title">
                    <thead>
                        <tr>
                            <th scope="col">Mã phiếu</th>
                            <th scope="col">Nhà cung cấp</th>
                            <th scope="col">Người tạo</th>
                            <th scope="col">Ngày lập</th>
                            <th scope="col">Số dòng</th>
                            <th scope="col">Tổng tiền</th>
                            <th scope="col">Trạng thái</th>
                            <th scope="col">Thao tác</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="po" items="${purchases}">
                            <c:url var="detailUrl" value="/admin/purchases/detail">
                                <c:param name="id" value="${po.id}"/>
                            </c:url>
                            <tr>
                                <td data-label="Mã phiếu"><code><strong><c:out value="${po.orderCode}"/></strong></code></td>
                                <td data-label="Nhà cung cấp"><c:out value="${po.supplierName}"/></td>
                                <td data-label="Người tạo"><c:out value="${po.createdByName}"/></td>
                                <td data-label="Ngày lập"><c:out value="${po.createdAtLabel}"/></td>
                                <td data-label="Số dòng">${po.itemCount}</td>
                                <td data-label="Tổng tiền"><fmt:formatNumber value="${po.totalCost}" pattern="#,##0"/> đ</td>
                                <td data-label="Trạng thái">
                                    <span class="badge ${po.status == 'RECEIVED' ? 'badge-success' : (po.status == 'CANCELED' ? 'badge-danger' : '')}">
                                        <c:out value="${po.status.label}"/>
                                    </span>
                                </td>
                                <td data-label="Thao tác">
                                    <a class="btn btn-outline btn-sm" href="<c:out value='${detailUrl}'/>">Chi tiết</a>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
    <t:admin-pagination path="/admin/purchases"/>
</t:layout>
