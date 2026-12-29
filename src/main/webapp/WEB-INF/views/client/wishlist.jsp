<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>

<t:layout title="Sản phẩm yêu thích" extraCss="/assets/css/account.css">
    <section class="lu-account-shell">
        <%@ include file="/WEB-INF/views/fragments/account-sidebar.jspf" %>

        <div class="lu-account-panel">
            <div class="lu-panel-head">
                <div class="lu-auth-head">
                    <h1>Sản phẩm yêu thích</h1>
                    <p class="lu-muted">Lưu lại những sản phẩm bạn quan tâm để dễ dàng chọn mua sau.</p>
                </div>
            </div>

            <c:choose>
                <c:when test="${empty items}">
                    <div class="lu-empty-box">
                        <p class="lu-muted">Bạn chưa lưu sản phẩm yêu thích nào.</p>
                        <a class="lu-btn lu-primary lu-btn-sm" href="<c:url value='/products'/>">
                            Khám phá sản phẩm
                        </a>
                    </div>
                </c:when>

                <c:otherwise>
                    <ul class="lu-wishlist-grid">
                        <c:forEach var="item" items="${items}">
                            <li class="lu-wishlist-card">
                                <c:choose>
                                    <c:when test="${item.available}">
                                        <c:url var="productUrl" value="/product">
                                            <c:param name="slug" value="${item.productSlug}"/>
                                        </c:url>
                                        <a class="lu-wishlist-media" href="<c:out value='${productUrl}'/>"
                                           aria-label="Xem <c:out value='${item.productName}'/>">
                                            <c:choose>
                                                <c:when test="${not empty item.primaryImageUrl}">
                                                    <img src="<c:url value='${item.primaryImageUrl}'/>"
                                                         alt="<c:out value='${item.productName}'/>"
                                                         width="320" height="240" loading="lazy">
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="lu-wishlist-placeholder">Ảnh đang được cập nhật</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </a>
                                    </c:when>
                                    <c:otherwise>
                                        <div class="lu-wishlist-media">
                                            <c:choose>
                                                <c:when test="${not empty item.primaryImageUrl}">
                                                    <img src="<c:url value='${item.primaryImageUrl}'/>"
                                                         alt="<c:out value='${item.productName}'/>"
                                                         width="320" height="240" loading="lazy">
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="lu-wishlist-placeholder">Ảnh đang được cập nhật</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </div>
                                    </c:otherwise>
                                </c:choose>

                                <div class="lu-wishlist-body">
                                    <div class="lu-wishlist-meta">
                                        <span class="lu-badge"><c:out value="${item.brandName}"/></span>
                                        <c:if test="${not item.available}">
                                            <span class="lu-badge lu-badge-muted">Tạm ẩn</span>
                                        </c:if>
                                    </div>

                                    <h2 class="lu-wishlist-title">
                                        <c:out value="${item.productName}"/>
                                    </h2>

                                    <p class="lu-muted">
                                        Danh mục: <c:out value="${item.categoryName}"/>
                                    </p>
                                    <p class="lu-muted lu-wishlist-date">
                                        Đã lưu: <c:out value="${item.addedAtFormatted}"/>
                                    </p>
                                </div>

                                <div class="lu-wishlist-actions">
                                    <c:if test="${item.available}">
                                        <a class="lu-btn lu-btn-outline lu-btn-sm" href="<c:out value='${productUrl}'/>">
                                            Xem sản phẩm
                                        </a>
                                    </c:if>

                                    <form method="post" action="<c:url value='/account/wishlist/remove'/>" data-submit-once>
                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="productId" value="${item.productId}">
                                        <button class="lu-btn lu-btn-danger-text lu-btn-sm" type="submit">
                                            Bỏ yêu thích
                                        </button>
                                    </form>
                                </div>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>
        </div>
    </section>
</t:layout>
