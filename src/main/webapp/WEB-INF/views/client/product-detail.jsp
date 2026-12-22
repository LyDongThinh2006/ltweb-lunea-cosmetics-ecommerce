<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="${product.name}" activeNav="products">
    <section class="breadcrumb-bar">
        <div class="container">
            <nav class="breadcrumb" aria-label="Điều hướng vị trí">
                <a href="<c:url value='/home'/>">Trang chủ</a>
                <span aria-hidden="true">/</span>
                <a href="<c:url value='/products'/>">Sản phẩm</a>
                <span aria-hidden="true">/</span>
                <c:url var="categoryUrl" value="/products">
                    <c:param name="categoryId" value="${product.categoryId}"/>
                </c:url>
                <a href="${categoryUrl}"><c:out value="${product.categoryName}"/></a>
                <span aria-hidden="true">/</span>
                <span class="breadcrumb-current" aria-current="page"><c:out value="${product.name}"/></span>
            </nav>
        </div>
    </section>

    <section class="section-sm">
        <div class="container">
            <div class="product-detail-grid">
                <%-- Cột trái: Ảnh chính và dải thumbnail --%>
                <div class="product-gallery">
                    <div class="product-gallery-stage tone-pearl">
                        <c:choose>
                            <c:when test="${not empty product.defaultImageUrl}">
                                <img
                                    id="product-main-image"
                                    src="<c:url value='${product.defaultImageUrl}'/>"
                                    alt="<c:out value='${product.name}'/>"
                                >
                            </c:when>
                            <c:otherwise>
                                <div class="product-media-placeholder"><span>LUNEA</span></div>
                            </c:otherwise>
                        </c:choose>
                    </div>

                    <c:if test="${product.hasImages}">
                        <div class="product-gallery-thumbs" role="list" aria-label="Ảnh sản phẩm">
                            <c:forEach var="img" items="${product.images}">
                                <c:url var="thumbUrl" value="${img.url}"/>
                                <button
                                    type="button"
                                    class="gallery-thumb ${img.url == product.defaultImageUrl ? 'is-active' : ''}"
                                    data-gallery-thumb
                                    data-image-url="${thumbUrl}"
                                    aria-label="Xem ảnh ${img.variantName != null ? fn:escapeXml(img.variantName) : fn:escapeXml(product.name)}"
                                >
                                    <img src="${thumbUrl}" alt="<c:out value='${product.name}'/>" loading="lazy">
                                </button>
                            </c:forEach>
                        </div>
                    </c:if>
                </div>

                <%-- Cột phải: Thông tin sản phẩm, chọn biến thể và thêm vào giỏ --%>
                <div class="product-buy-box">
                    <div class="product-detail-brand-row">
                        <c:url var="brandUrl" value="/products">
                            <c:param name="brandId" value="${product.brandId}"/>
                        </c:url>
                        <a class="product-detail-brand" href="${brandUrl}">
                            <c:out value="${product.brandName}"/>
                        </a>
                        <c:if test="${not empty product.brandOrigin}">
                            <span class="badge"><c:out value="${product.brandOrigin}"/></span>
                        </c:if>
                    </div>

                    <h1 class="product-detail-title"><c:out value="${product.name}"/></h1>

                    <c:choose>
                        <c:when test="${product.hasVariants}">
                            <c:set var="dv" value="${product.defaultVariant}"/>

                            <div class="product-price-panel">
                                <p class="product-detail-price" id="selected-variant-price">
                                    <fmt:formatNumber value="${dv.price}" pattern="#,##0"/> đ
                                </p>
                                <div class="product-detail-status-row">
                                    <span class="caption">
                                        SKU: <strong id="selected-variant-sku"><c:out value="${dv.sku}"/></strong>
                                    </span>
                                    <span
                                        id="selected-variant-stock"
                                        class="badge ${dv.inStock ? 'badge-success' : 'badge-warning'}"
                                    >
                                        <c:choose>
                                            <c:when test="${dv.inStock}">
                                                Còn ${dv.availableQuantity} sản phẩm
                                            </c:when>
                                            <c:otherwise>
                                                Tạm hết hàng
                                            </c:otherwise>
                                        </c:choose>
                                    </span>
                                </div>
                                <p
                                    id="selected-variant-attrs"
                                    class="caption product-variant-attrs"
                                    <c:if test="${empty dv.attributeSummary}">hidden</c:if>
                                >
                                    <c:out value="${dv.attributeSummary}"/>
                                </p>
                            </div>

                            <div class="variant-section">
                                <span class="form-label">Chọn phiên bản</span>
                                <div class="variant-grid" data-variant-selector>
                                    <c:forEach var="variant" items="${product.variants}">
                                        <fmt:formatNumber var="variantPriceLabel" value="${variant.price}" pattern="#,##0"/>
                                        <c:set var="variantImageUrl" value=""/>
                                        <c:if test="${not empty variant.primaryImageUrl}">
                                            <c:url var="variantImageUrl" value="${variant.primaryImageUrl}"/>
                                        </c:if>
                                        <button
                                            type="button"
                                            class="variant-option ${variant.id == dv.id ? 'is-active' : ''} ${not variant.inStock ? 'is-out-of-stock' : ''}"
                                            data-variant-id="${variant.id}"
                                            data-price-label="${variantPriceLabel} đ"
                                            data-sku="${fn:escapeXml(variant.sku)}"
                                            data-stock="${variant.availableQuantity}"
                                            data-image-url="${variantImageUrl}"
                                            data-attr-summary="${fn:escapeXml(variant.attributeSummary)}"
                                            aria-pressed="${variant.id == dv.id ? 'true' : 'false'}"
                                        >
                                            <span class="variant-option-name"><c:out value="${variant.variantName}"/></span>
                                            <span class="variant-option-price">${variantPriceLabel} đ</span>
                                            <c:if test="${not empty variant.attributeSummary}">
                                                <span class="variant-option-attrs"><c:out value="${variant.attributeSummary}"/></span>
                                            </c:if>
                                            <c:if test="${not variant.inStock}">
                                                <span class="variant-option-out">Hết hàng</span>
                                            </c:if>
                                        </button>
                                    </c:forEach>
                                </div>
                            </div>

                            <form
                                method="post"
                                action="<c:url value='/cart/add'/>"
                                class="add-to-cart-form"
                                data-submit-once
                            >
                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                <input type="hidden" name="variantId" id="selected-variant-id" value="${dv.id}">

                                <div class="purchase-controls">
                                    <div class="qty-field">
                                        <label class="form-label" for="selected-variant-qty">Số lượng</label>
                                        <input
                                            id="selected-variant-qty"
                                            class="form-control qty-input"
                                            type="number"
                                            name="quantity"
                                            value="1"
                                            min="1"
                                            max="${dv.maxOrderQuantity}"
                                            required
                                        >
                                    </div>
                                    <div class="purchase-submit">
                                        <button
                                            type="submit"
                                            id="add-to-cart-btn"
                                            class="btn btn-primary btn-lg btn-block"
                                            ${dv.inStock ? '' : 'disabled'}
                                        >
                                            ${dv.inStock ? 'Thêm vào giỏ hàng' : 'Tạm hết hàng'}
                                        </button>
                                    </div>
                                </div>
                            </form>
                        </c:when>
                        <c:otherwise>
                            <div class="alert alert-warning" role="alert">
                                <span>Sản phẩm hiện chưa có phiên bản đang mở bán. Vui lòng quay lại sau.</span>
                            </div>
                        </c:otherwise>
                    </c:choose>

                    <c:if test="${not empty product.skinTypes}">
                        <div class="detail-skin-types">
                            <span class="form-label">Phù hợp với loại da</span>
                            <div class="chip-list">
                                <c:forEach var="skinType" items="${product.skinTypes}">
                                    <c:url var="skinUrl" value="/products">
                                        <c:param name="skinTypeId" value="${skinType.id}"/>
                                    </c:url>
                                    <a class="chip" href="${skinUrl}"><c:out value="${skinType.name}"/></a>
                                </c:forEach>
                            </div>
                        </div>
                    </c:if>

                    <div class="detail-commitments">
                        <span>✓ Chính hãng 100%</span>
                        <span>✓ Minh bạch thành phần</span>
                        <span>✓ Đổi trả theo chính sách LUNEA</span>
                    </div>
                </div>
            </div>
        </div>
    </section>

    <section class="section-sm section-surface">
        <div class="container">
            <div class="detail-info-grid">
                <article class="card detail-info-card">
                    <h2>Mô tả sản phẩm</h2>
                    <c:choose>
                        <c:when test="${not empty product.description}">
                            <p class="detail-prose"><c:out value="${product.description}"/></p>
                        </c:when>
                        <c:otherwise>
                            <p class="text-secondary">Thông tin mô tả chi tiết đang được cập nhật.</p>
                        </c:otherwise>
                    </c:choose>
                </article>

                <article class="card detail-info-card">
                    <h2>Bảng thành phần</h2>
                    <c:choose>
                        <c:when test="${not empty product.ingredients}">
                            <p class="detail-prose"><c:out value="${product.ingredients}"/></p>
                        </c:when>
                        <c:otherwise>
                            <p class="text-secondary">Bảng thành phần đang được cập nhật từ nhà sản xuất.</p>
                        </c:otherwise>
                    </c:choose>
                </article>

                <article class="card detail-info-card">
                    <h2>Hướng dẫn sử dụng</h2>
                    <c:choose>
                        <c:when test="${not empty product.usageGuide}">
                            <p class="detail-prose"><c:out value="${product.usageGuide}"/></p>
                        </c:when>
                        <c:otherwise>
                            <p class="text-secondary">Sử dụng theo khuyến nghị của thương hiệu và phù hợp với chu trình chăm sóc da hằng ngày.</p>
                        </c:otherwise>
                    </c:choose>
                </article>
            </div>
        </div>
    </section>

    <%-- Khu vực dành cho Đánh giá sản phẩm (A07) --%>
    <section class="section-sm" id="product-reviews">
        <div class="container">
            <div class="card">
                <div class="section-header">
                    <div>
                        <p class="eyebrow">CẢM NHẬN TỪ KHÁCH HÀNG</p>
                        <h2>Đánh giá sản phẩm</h2>
                    </div>
                </div>
                <p class="text-secondary">
                    Chưa có đánh giá nào cho sản phẩm này. Khách hàng đã hoàn tất đơn hàng có thể chia sẻ trải nghiệm sử dụng tại đây.
                </p>
            </div>
        </div>
    </section>

    <c:if test="${not empty relatedProducts}">
        <section class="section-sm section-surface">
            <div class="container">
                <div class="section-header">
                    <div>
                        <p class="eyebrow">GỢI Ý CÙNG DANH MỤC</p>
                        <h2>Sản phẩm liên quan</h2>
                    </div>
                    <c:url var="moreInCategoryUrl" value="/products">
                        <c:param name="categoryId" value="${product.categoryId}"/>
                    </c:url>
                    <a class="btn btn-outline btn-sm" href="${moreInCategoryUrl}">Xem thêm</a>
                </div>

                <div class="grid grid-4">
                    <c:forEach var="rel" items="${relatedProducts}">
                        <c:url var="relUrl" value="/product">
                            <c:param name="slug" value="${rel.slug}"/>
                        </c:url>
                        <article class="product-card">
                            <a class="product-media tone-pearl" href="${relUrl}">
                                <c:choose>
                                    <c:when test="${not empty rel.primaryImageUrl}">
                                        <img src="<c:url value='${rel.primaryImageUrl}'/>" alt="<c:out value='${rel.name}'/>" loading="lazy">
                                    </c:when>
                                    <c:otherwise>
                                        <div class="product-media-placeholder"><span>LUNEA</span></div>
                                    </c:otherwise>
                                </c:choose>
                                <c:if test="${not rel.inStock}">
                                    <span class="badge badge-warning product-stock-badge">Tạm hết hàng</span>
                                </c:if>
                            </a>
                            <div class="product-body">
                                <span class="product-brand"><c:out value="${rel.brandName}"/></span>
                                <h3 class="product-title">
                                    <a href="${relUrl}"><c:out value="${rel.name}"/></a>
                                </h3>
                                <div class="product-footer">
                                    <span class="price-text">
                                        <c:choose>
                                            <c:when test="${empty rel.minPrice}">
                                                Liên hệ
                                            </c:when>
                                            <c:when test="${rel.hasPriceRange}">
                                                <fmt:formatNumber value="${rel.minPrice}" pattern="#,##0"/> đ
                                                –
                                                <fmt:formatNumber value="${rel.maxPrice}" pattern="#,##0"/> đ
                                            </c:when>
                                            <c:otherwise>
                                                <fmt:formatNumber value="${rel.minPrice}" pattern="#,##0"/> đ
                                            </c:otherwise>
                                        </c:choose>
                                    </span>
                                    <a class="btn btn-outline btn-sm btn-block" href="${relUrl}">Xem chi tiết</a>
                                </div>
                            </div>
                        </article>
                    </c:forEach>
                </div>
            </div>
        </section>
    </c:if>
</t:layout>
