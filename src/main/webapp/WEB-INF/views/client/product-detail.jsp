<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="${product.name}" activeNav="products" extraCss="/assets/css/catalog.css?v=20261228"
          extraJs="/assets/js/catalog.js?v=20261228">
    <c:url var="detailUrl" value="/product"><c:param name="slug" value="${product.slug}"/></c:url>
    <c:set var="wishlistReturn" value="${fn:substring(detailUrl, fn:length(pageContext.request.contextPath),
            fn:length(detailUrl))}"/>
    <fmt:setLocale value="vi_VN"/>
    <c:set var="selected" value="${product.defaultVariant}"/>
    <c:set var="mainImage" value="${product.defaultImageUrl}"/>
    <section class="container catalog-page" aria-labelledby="product-title" data-product-detail>
        <nav class="cart-breadcrumb" aria-label="Đường dẫn">
            <a href="<c:url value='/home'/>">Trang chủ</a><span aria-hidden="true">/</span>
            <a href="<c:url value='/products'/>">Sản phẩm</a><span aria-hidden="true">/</span>
            <a href="<c:url value='/products'><c:param name='categoryId' value='${product.categoryId}'/></c:url>">
                <c:out value="${product.categoryName}"/>
            </a>
        </nav>
        <div class="catalog-detail">
            <figure class="catalog-gallery">
                <div class="catalog-photo">
                    <c:choose>
                        <c:when test="${not empty mainImage}">
                            <img id="catalog-main-photo" src="<c:url value='${mainImage}'/>" width="520" height="560"
                                 alt="<c:out value='${product.name}'/>">
                        </c:when>
                        <c:otherwise><span class="text-secondary">Ảnh đang được cập nhật</span></c:otherwise>
                    </c:choose>
                </div>
                <c:if test="${not empty product.images}">
                    <ul class="catalog-thumbs" aria-label="Ảnh sản phẩm">
                        <c:forEach var="image" items="${product.images}" varStatus="status">
                            <li><a data-gallery-photo href="<c:url value='${image.url}'/>">
                                <img src="<c:url value='${image.url}'/>" width="72" height="72"
                                     alt="Ảnh ${status.count} của <c:out value='${product.name}'/>" loading="lazy">
                            </a></li>
                        </c:forEach>
                    </ul>
                </c:if>
            </figure>
            <div class="catalog-product-info">
                <p class="eyebrow"><c:out value="${product.brandName}"/></p>
                <h1 id="product-title"><c:out value="${product.name}"/></h1>
                <c:if test="${not empty product.description}">
                    <p class="catalog-description"><c:out value="${product.description}"/></p>
                </c:if>
                <c:choose>
                    <c:when test="${empty selected}">
                        <p class="text-secondary">Sản phẩm chưa mở bán.</p>
                    </c:when>
                    <c:otherwise>
                        <dl class="catalog-variant-facts" aria-live="polite">
                            <dt>Giá</dt><dd class="price-text" data-product-price><fmt:formatNumber value="${selected.price}" maxFractionDigits="2"/> ₫</dd>
                            <dt>SKU</dt><dd data-product-sku><c:out value="${selected.sku}"/></dd>
                            <dt>Tình trạng</dt>
                            <dd data-product-stock><c:choose>
                                <c:when test="${selected.inStock}">Còn ${selected.availableQuantity} sản phẩm</c:when>
                                <c:otherwise>Tạm hết hàng</c:otherwise>
                            </c:choose></dd>
                        </dl>
                        <p class="text-secondary" data-product-attributes
                           ${empty selected.attributeSummary ? 'hidden' : ''}><c:out value="${selected.attributeSummary}"/></p>
                        <c:set var="canBuy" value="${empty sessionScope.user or sessionScope.user.customer}"/>
                        <form class="catalog-purchase" method="post" action="<c:url value='/cart/add'/>" data-submit-once>
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="productSlug" value="<c:out value='${product.slug}'/>">
                            <label for="product-variant">Biến thể</label>
                            <select class="form-select" name="variantId" id="product-variant" required>
                                <c:forEach var="variant" items="${product.variants}">
                                    <fmt:formatNumber var="priceLabel" value="${variant.price}" maxFractionDigits="2"/>
                                    <option value="${variant.id}" data-price="${priceLabel} ₫" data-sku="<c:out value='${variant.sku}'/>"
                                            data-attributes="<c:out value='${variant.attributeSummary}'/>"
                                            data-stock="${variant.availableQuantity}" data-limit="${variant.maxOrderQuantity}"
                                            <c:if test="${not empty variant.primaryImageUrl}">data-image="<c:url value='${variant.primaryImageUrl}'/>"</c:if>
                                            ${variant.id eq selected.id ? 'selected' : ''}
                                            ${canBuy and not variant.inStock ? 'disabled' : ''}>
                                        <c:out value="${variant.variantName}"/> · ${priceLabel} ₫<c:if test="${not variant.inStock}"> · Hết hàng</c:if>
                                    </option>
                                </c:forEach>
                            </select>
                            <c:if test="${canBuy and selected.inStock}">
                                <label for="product-quantity">Số lượng</label>
                                <div class="catalog-quantity-stepper">
                                    <button type="button" data-quantity-step="-1" aria-label="Giảm số lượng"
                                            aria-controls="product-quantity" hidden>
                                        <t:storefront-icon name="minus" size="20"/>
                                    </button>
                                    <input class="form-control catalog-quantity" type="number" id="product-quantity"
                                           name="quantity" min="1" max="${selected.maxOrderQuantity}" step="1"
                                           value="1" inputmode="numeric" required>
                                    <button type="button" data-quantity-step="1" aria-label="Tăng số lượng"
                                            aria-controls="product-quantity" hidden>
                                        <t:storefront-icon name="plus" size="20"/>
                                    </button>
                                </div>
                                <button class="btn btn-primary" type="submit">Thêm vào giỏ</button>
                                <p class="form-submit-status" role="status" data-submit-status></p>
                            </c:if>
                        </form>
                    </c:otherwise>
                </c:choose>
                <t:wishlist-action productId="${product.id}" productName="${product.name}" returnTo="${wishlistReturn}"/>
            </div>
        </div>
        <c:if test="${not empty product.ingredients or not empty product.usageGuide or not empty product.skinTypes}">
            <section class="catalog-details-panel" aria-labelledby="product-info-title">
                <h2 id="product-info-title">Thông tin sản phẩm</h2>
                <c:if test="${not empty product.ingredients}">
                    <h3>Thành phần</h3><p class="catalog-description"><c:out value="${product.ingredients}"/></p>
                </c:if>
                <c:if test="${not empty product.usageGuide}">
                    <h3>Cách dùng</h3><p class="catalog-description"><c:out value="${product.usageGuide}"/></p>
                </c:if>
                <c:if test="${not empty product.skinTypes}">
                    <h3>Loại da phù hợp</h3>
                    <ul><c:forEach var="skin" items="${product.skinTypes}"><li><c:out value="${skin.name}"/></li></c:forEach></ul>
                </c:if>
            </section>
        </c:if>
        <section class="catalog-details-panel" aria-labelledby="product-reviews">
            <h2 id="product-reviews">Đánh giá sản phẩm</h2>
            <c:choose>
                <c:when test="${empty reviews}"><p>Chưa có đánh giá.</p></c:when>
                <c:otherwise>
                    <ul class="catalog-reviews">
                        <c:forEach var="review" items="${reviews}">
                            <li><article>
                                <h3><c:out value="${review.customerName}"/> · <c:out value="${review.rating}"/>/5 sao</h3>
                                <p class="text-secondary"><c:out value="${review.createdAtText}"/></p>
                                <p class="catalog-description"><c:out value="${review.comment}"/></p>
                            </article></li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>
            <c:if test="${canReview}">
                <form class="catalog-review-form" method="post" action="<c:url value='/account/reviews'/>" data-submit-once>
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                    <input type="hidden" name="productId" value="${product.id}">
                    <input type="hidden" name="returnUrl" value="${fn:escapeXml(wishlistReturn)}">
                    <label for="review-rating">Điểm đánh giá</label>
                    <select id="review-rating" class="form-select" name="rating" required>
                        <option value="">Chọn số sao</option>
                        <c:forEach var="rating" begin="1" end="5">
                            <option value="${rating}">${rating}/5 sao</option>
                        </c:forEach>
                    </select>
                    <label for="review-comment">Bình luận</label>
                    <textarea id="review-comment" class="form-control" name="comment" rows="4" maxlength="2000"></textarea>
                    <button class="btn btn-primary" type="submit">Gửi đánh giá</button>
                </form>
            </c:if>
        </section>
        <c:if test="${not empty relatedProducts}">
            <section class="catalog-details-panel" aria-labelledby="related-products-title">
                <h2 id="related-products-title">Sản phẩm liên quan</h2>
                <div class="catalog-grid">
                    <c:forEach var="product" items="${relatedProducts}">
                        <%@ include file="/WEB-INF/views/fragments/product-card.jspf" %>
                    </c:forEach>
                </div>
            </section>
        </c:if>
    </section>
</t:layout>
