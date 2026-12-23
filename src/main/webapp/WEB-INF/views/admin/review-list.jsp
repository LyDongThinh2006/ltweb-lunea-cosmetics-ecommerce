<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Quản lý đánh giá" admin="true" activeNav="reviews" extraCss="/assets/css/admin-account.css">
    <section class="la-admin">
        <div class="la-panel">
            <div class="la-panel-head">
                <div>
                    <span class="la-kicker">LUNEA / HÀNG HÓA</span>
                    <h1>Quản lý đánh giá</h1>
                    <p class="la-muted">Kiểm duyệt đánh giá từ khách hàng đã mua hàng; chỉ đánh giá đang hiển thị mới xuất hiện trên trang sản phẩm.</p>
                </div>
            </div>

            <c:choose>
                <c:when test="${empty reviews}">
                    <div class="la-empty">Chưa có đánh giá sản phẩm nào.</div>
                </c:when>
                <c:otherwise>
                    <div class="la-table-wrap">
                        <table class="la-table">
                            <thead>
                            <tr>
                                <th>Sản phẩm</th>
                                <th>Khách hàng</th>
                                <th>Điểm</th>
                                <th>Bình luận</th>
                                <th>Trạng thái</th>
                                <th>Thao tác</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="rv" items="${reviews}">
                                <tr>
                                    <td data-label="Sản phẩm">
                                        <div>
                                            <strong><c:out value="${rv.productName}"/></strong>
                                            <span class="la-cell-sub"><c:out value="${rv.createdAtText}"/></span>
                                        </div>
                                    </td>
                                    <td data-label="Khách hàng">
                                        <div>
                                            <strong><c:out value="${rv.customerName}"/></strong>
                                            <span class="la-cell-sub"><c:out value="${rv.customerEmail}"/></span>
                                        </div>
                                    </td>
                                    <td data-label="Điểm">
                                        <span class="la-rating">★ <c:out value="${rv.rating}"/> / 5</span>
                                    </td>
                                    <td data-label="Bình luận">
                                        <div class="la-review-comment">
                                            <c:choose>
                                                <c:when test="${not empty rv.comment}">
                                                    <c:out value="${rv.comment}"/>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="la-muted">Không có nội dung</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </div>
                                    </td>
                                    <td data-label="Trạng thái">
                                        <c:choose>
                                            <c:when test="${rv.hidden}">
                                                <span class="la-tag la-tag-locked">Đã ẩn</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="la-tag la-tag-active">Hiển thị</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td data-label="Thao tác">
                                        <div class="la-actions">
                                            <c:choose>
                                                <c:when test="${rv.hidden}">
                                                    <form method="post" action="<c:url value='/admin/reviews/show'/>" data-submit-once>
                                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                        <input type="hidden" name="id" value="${rv.id}">
                                                        <button class="la-btn la-btn-success la-btn-sm" type="submit">Hiện</button>
                                                    </form>
                                                </c:when>
                                                <c:otherwise>
                                                    <form method="post" action="<c:url value='/admin/reviews/hide'/>"
                                                          data-submit-once data-confirm="Ẩn đánh giá này khỏi trang sản phẩm?">
                                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                        <input type="hidden" name="id" value="${rv.id}">
                                                        <button class="la-btn la-btn-danger la-btn-sm" type="submit">Ẩn</button>
                                                    </form>
                                                </c:otherwise>
                                            </c:choose>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </section>
</t:layout>
