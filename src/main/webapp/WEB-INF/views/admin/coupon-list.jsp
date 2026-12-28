<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Quản lý mã giảm giá" admin="true" activeNav="coupons">
    <div class="page-toolbar">
        <div>
            <p class="eyebrow">CẤU HÌNH BÁN HÀNG</p>
            <h1 id="coupons-title">Mã giảm giá (Coupon)</h1>
        </div>
        <a class="btn btn-primary" href="<c:url value='/admin/coupons/new'/>">+ Tạo mã giảm giá</a>
    </div>

    <c:choose>
        <c:when test="${empty coupons}">
            <section class="empty-state">
                <h2>${pageNumber gt 1 ? 'Trang này không có mã giảm giá' : 'Chưa có mã giảm giá nào'}</h2>
                <p class="text-secondary">Tạo mã giảm giá theo phần trăm hoặc số tiền cố định cho khách hàng.</p>
                <a class="btn btn-primary" href="<c:url value='/admin/coupons/new'/>">Tạo mã giảm giá</a>
            </section>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table class="data-table responsive-data-table" aria-labelledby="coupons-title">
                    <thead>
                        <tr>
                            <th scope="col">Mã</th>
                            <th scope="col">Mức giảm</th>
                            <th scope="col">Đơn tối thiểu</th>
                            <th scope="col">Lượt dùng</th>
                            <th scope="col">Hiệu lực</th>
                            <th scope="col">Trạng thái</th>
                            <th scope="col">Thao tác</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="c" items="${coupons}">
                            <c:url var="editUrl" value="/admin/coupons/edit">
                                <c:param name="id" value="${c.id}"/>
                            </c:url>
                            <tr>
                                <td data-label="Mã">
                                    <code><strong><c:out value="${c.code}"/></strong></code>
                                    <c:if test="${c.referenced}">
                                        <span class="caption">(Đã dùng)</span>
                                    </c:if>
                                </td>
                                <td data-label="Mức giảm">
                                    <c:choose>
                                        <c:when test="${c.discountType == 'PERCENTAGE'}">
                                            <fmt:formatNumber value="${c.discountValue}" pattern="#,##0.##"/>%
                                        </c:when>
                                        <c:otherwise>
                                            <fmt:formatNumber value="${c.discountValue}" pattern="#,##0"/> đ
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td data-label="Đơn tối thiểu">
                                    <fmt:formatNumber value="${c.minOrderValue}" pattern="#,##0"/> đ
                                </td>
                                <td data-label="Lượt dùng">
                                    ${c.usedCount} / <c:out value="${c.usageLimit != null ? c.usageLimit : '∞'}"/>
                                </td>
                                <td data-label="Hiệu lực">
                                    <span class="caption"><c:out value="${c.startDateInput}"/> &rarr; <c:out value="${c.endDateInput}"/></span>
                                </td>
                                <td data-label="Trạng thái">
                                    <c:choose>
                                        <c:when test="${c.active}">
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
                                        <form method="post" action="<c:url value='/admin/coupons/toggle'/>" data-submit-once>
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="id" value="${c.id}">
                                            <button type="submit" class="btn btn-outline btn-sm">
                                                <c:out value="${c.active ? 'Tắt' : 'Bật'}"/>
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
    <t:admin-pagination path="/admin/coupons"/>
</t:layout>
