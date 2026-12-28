<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Quản lý vận chuyển" admin="true" activeNav="shipping">
    <div class="page-toolbar">
        <div>
            <p class="eyebrow">CẤU HÌNH BÁN HÀNG</p>
            <h1 id="shipping-title">Phương thức vận chuyển</h1>
        </div>
        <a class="btn btn-primary" href="<c:url value='/admin/shipping/new'/>">+ Thêm phương thức</a>
    </div>

    <c:choose>
        <c:when test="${empty shippingMethods}">
            <section class="empty-state">
                <c:choose>
                    <c:when test="${pageNumber gt 1}"><h2>Trang này không có phương thức vận chuyển</h2></c:when>
                    <c:otherwise><h2>Chưa có phương thức vận chuyển nào</h2></c:otherwise>
                </c:choose>
                <p class="text-secondary">Thêm phương thức giao hàng để khách có thể đặt đơn.</p>
                <a class="btn btn-primary" href="<c:url value='/admin/shipping/new'/>">Thêm phương thức</a>
            </section>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table class="data-table responsive-data-table" aria-labelledby="shipping-title">
                    <thead>
                        <tr>
                            <th scope="col">ID</th>
                            <th scope="col">Tên phương thức</th>
                            <th scope="col">Phí cơ bản</th>
                            <th scope="col">Dự kiến</th>
                            <th scope="col">Trạng thái</th>
                            <th scope="col">Thao tác</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="m" items="${shippingMethods}">
                            <c:url var="editUrl" value="/admin/shipping/edit">
                                <c:param name="id" value="${m.id}"/>
                            </c:url>
                            <tr>
                                <td data-label="ID">#<c:out value="${m.id}"/></td>
                                <td data-label="Tên phương thức">
                                    <strong><c:out value="${m.name}"/></strong>
                                    <c:if test="${m.referenced}">
                                        <span class="caption">(Đã có đơn)</span>
                                    </c:if>
                                </td>
                                <td data-label="Phí cơ bản"><fmt:formatNumber value="${m.baseFee}" pattern="#,##0"/> đ</td>
                                <td data-label="Dự kiến">${m.estimatedDays} ngày</td>
                                <td data-label="Trạng thái">
                                    <c:choose>
                                        <c:when test="${m.active}">
                                            <span class="badge badge-success">Đang bật</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge">Đã tắt</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td data-label="Thao tác">
                                    <div class="table-actions">
                                        <a class="btn btn-outline btn-sm" href="<c:out value='${editUrl}'/>">Sửa</a>
                                        <form method="post" action="<c:url value='/admin/shipping/toggle'/>" data-submit-once>
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="id" value="${m.id}">
                                            <button type="submit" class="btn btn-outline btn-sm">
                                                <c:out value="${m.active ? 'Tắt' : 'Bật'}"/>
                                            </button>
                                        </form>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
    <t:admin-pagination path="/admin/shipping"/>
</t:layout>
