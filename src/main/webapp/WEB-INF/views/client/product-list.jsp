<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Sản phẩm" activeNav="products">
    <section class="catalog-header">
        <div class="container">
            <p class="eyebrow">BỘ SƯU TẬP LUNEA</p>
            <c:choose>
                <c:when test="${not empty filter.keyword}">
                    <h1>Kết quả cho &ldquo;<c:out value="${filter.keyword}"/>&rdquo;</h1>
                </c:when>
                <c:otherwise>
                    <h1>Tất cả sản phẩm</h1>
                </c:otherwise>
            </c:choose>
            <p class="text-secondary catalog-subtitle">
                Lọc nhanh theo danh mục, thương hiệu, loại da và ngân sách để tìm sản phẩm phù hợp nhất với làn da của bạn.
            </p>
        </div>
    </section>

    <section class="section-sm">
        <div class="container catalog-shell">
            <aside class="catalog-sidebar" aria-label="Bộ lọc sản phẩm">
                <div class="catalog-filter-header">
                    <h2 class="catalog-filter-title">Bộ lọc</h2>
                    <c:if test="${filter.hasActiveFilters}">
                        <a class="catalog-reset-link" href="<c:url value='/products'/>">Xóa lọc</a>
                    </c:if>
                </div>

                <form method="get" action="<c:url value='/products'/>" class="catalog-filter-form">
                    <c:if test="${not empty filter.sort and filter.sort != 'newest'}">
                        <input type="hidden" name="sort" value="${fn:escapeXml(filter.sort)}">
                    </c:if>

                    <div class="form-group">
                        <label class="form-label" for="filter-keyword">Từ khóa</label>
                        <input
                            id="filter-keyword"
                            class="form-control"
                            type="search"
                            name="keyword"
                            maxlength="120"
                            value="${fn:escapeXml(filter.keyword)}"
                            placeholder="Tên sản phẩm, thương hiệu..."
                        >
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="filter-category">Danh mục</label>
                        <select id="filter-category" class="form-control" name="categoryId">
                            <option value="">Tất cả danh mục</option>
                            <c:forEach var="cat" items="${categories}">
                                <option value="${cat.id}" ${filter.categoryId == cat.id ? 'selected' : ''}>
                                    <c:out value="${cat.displayName}"/>
                                </option>
                            </c:forEach>
                        </select>
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="filter-brand">Thương hiệu</label>
                        <select id="filter-brand" class="form-control" name="brandId">
                            <option value="">Tất cả thương hiệu</option>
                            <c:forEach var="brand" items="${brands}">
                                <option value="${brand.id}" ${filter.brandId == brand.id ? 'selected' : ''}>
                                    <c:out value="${brand.name}"/>
                                </option>
                            </c:forEach>
                        </select>
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="filter-skin-type">Loại da phù hợp</label>
                        <select id="filter-skin-type" class="form-control" name="skinTypeId">
                            <option value="">Mọi loại da</option>
                            <c:forEach var="skinType" items="${skinTypes}">
                                <option value="${skinType.id}" ${filter.skinTypeId == skinType.id ? 'selected' : ''}>
                                    <c:out value="${skinType.name}"/>
                                </option>
                            </c:forEach>
                        </select>
                    </div>

                    <div class="form-group">
                        <span class="form-label">Khoảng giá (VNĐ)</span>
                        <div class="price-range-grid">
                            <div>
                                <label class="sr-only" for="filter-min-price">Giá tối thiểu</label>
                                <input
                                    id="filter-min-price"
                                    class="form-control"
                                    type="number"
                                    name="minPrice"
                                    min="0"
                                    step="1000"
                                    value="${filter.minPrice}"
                                    placeholder="Từ"
                                >
                            </div>
                            <span class="price-range-sep" aria-hidden="true">–</span>
                            <div>
                                <label class="sr-only" for="filter-max-price">Giá tối đa</label>
                                <input
                                    id="filter-max-price"
                                    class="form-control"
                                    type="number"
                                    name="maxPrice"
                                    min="0"
                                    step="1000"
                                    value="${filter.maxPrice}"
                                    placeholder="Đến"
                                >
                            </div>
                        </div>
                    </div>

                    <div class="catalog-filter-actions">
                        <button type="submit" class="btn btn-primary btn-block">Áp dụng bộ lọc</button>
                        <c:if test="${filter.hasActiveFilters}">
                            <a class="btn btn-ghost btn-block" href="<c:url value='/products'/>">Đặt lại tất cả</a>
                        </c:if>
                    </div>
                </form>
            </aside>

            <div class="catalog-main">
                <c:if test="${filter.priceRangeInvalid}">
                    <div class="alert alert-warning catalog-alert" role="alert">
                        <span>Giá tối thiểu đang lớn hơn giá tối đa. Vui lòng điều chỉnh khoảng giá hợp lệ để xem kết quả.</span>
                    </div>
                </c:if>

                <div class="catalog-toolbar">
                    <p class="catalog-count">
                        <c:choose>
                            <c:when test="${page.totalItems == 0}">
                                Tìm thấy <strong>0</strong> sản phẩm
                            </c:when>
                            <c:when test="${empty page.items}">
                                Tổng cộng <strong>${page.totalItems}</strong> sản phẩm (Trang ${page.page}/${page.totalPages})
                            </c:when>
                            <c:otherwise>
                                Hiển thị <strong>${page.startItem}–${page.endItem}</strong> trong <strong>${page.totalItems}</strong> sản phẩm
                            </c:otherwise>
                        </c:choose>
                    </p>

                    <div class="catalog-sort" aria-label="Sắp xếp sản phẩm">
                        <span class="catalog-sort-label">Sắp xếp:</span>
                        <div class="chip-list">
                            <c:url var="sortNewestUrl" value="/products">
                                <c:if test="${not empty filter.keyword}"><c:param name="keyword" value="${filter.keyword}"/></c:if>
                                <c:if test="${not empty filter.categoryId}"><c:param name="categoryId" value="${filter.categoryId}"/></c:if>
                                <c:if test="${not empty filter.brandId}"><c:param name="brandId" value="${filter.brandId}"/></c:if>
                                <c:if test="${not empty filter.skinTypeId}"><c:param name="skinTypeId" value="${filter.skinTypeId}"/></c:if>
                                <c:if test="${not empty filter.minPrice}"><c:param name="minPrice" value="${filter.minPrice}"/></c:if>
                                <c:if test="${not empty filter.maxPrice}"><c:param name="maxPrice" value="${filter.maxPrice}"/></c:if>
                                <c:param name="sort" value="newest"/>
                            </c:url>
                            <a class="chip ${filter.sort == 'newest' ? 'is-active' : ''}" href="${sortNewestUrl}">Mới nhất</a>

                            <c:url var="sortPriceAscUrl" value="/products">
                                <c:if test="${not empty filter.keyword}"><c:param name="keyword" value="${filter.keyword}"/></c:if>
                                <c:if test="${not empty filter.categoryId}"><c:param name="categoryId" value="${filter.categoryId}"/></c:if>
                                <c:if test="${not empty filter.brandId}"><c:param name="brandId" value="${filter.brandId}"/></c:if>
                                <c:if test="${not empty filter.skinTypeId}"><c:param name="skinTypeId" value="${filter.skinTypeId}"/></c:if>
                                <c:if test="${not empty filter.minPrice}"><c:param name="minPrice" value="${filter.minPrice}"/></c:if>
                                <c:if test="${not empty filter.maxPrice}"><c:param name="maxPrice" value="${filter.maxPrice}"/></c:if>
                                <c:param name="sort" value="price_asc"/>
                            </c:url>
                            <a class="chip ${filter.sort == 'price_asc' ? 'is-active' : ''}" href="${sortPriceAscUrl}">Giá tăng dần</a>

                            <c:url var="sortPriceDescUrl" value="/products">
                                <c:if test="${not empty filter.keyword}"><c:param name="keyword" value="${filter.keyword}"/></c:if>
                                <c:if test="${not empty filter.categoryId}"><c:param name="categoryId" value="${filter.categoryId}"/></c:if>
                                <c:if test="${not empty filter.brandId}"><c:param name="brandId" value="${filter.brandId}"/></c:if>
                                <c:if test="${not empty filter.skinTypeId}"><c:param name="skinTypeId" value="${filter.skinTypeId}"/></c:if>
                                <c:if test="${not empty filter.minPrice}"><c:param name="minPrice" value="${filter.minPrice}"/></c:if>
                                <c:if test="${not empty filter.maxPrice}"><c:param name="maxPrice" value="${filter.maxPrice}"/></c:if>
                                <c:param name="sort" value="price_desc"/>
                            </c:url>
                            <a class="chip ${filter.sort == 'price_desc' ? 'is-active' : ''}" href="${sortPriceDescUrl}">Giá giảm dần</a>

                            <c:url var="sortNameAscUrl" value="/products">
                                <c:if test="${not empty filter.keyword}"><c:param name="keyword" value="${filter.keyword}"/></c:if>
                                <c:if test="${not empty filter.categoryId}"><c:param name="categoryId" value="${filter.categoryId}"/></c:if>
                                <c:if test="${not empty filter.brandId}"><c:param name="brandId" value="${filter.brandId}"/></c:if>
                                <c:if test="${not empty filter.skinTypeId}"><c:param name="skinTypeId" value="${filter.skinTypeId}"/></c:if>
                                <c:if test="${not empty filter.minPrice}"><c:param name="minPrice" value="${filter.minPrice}"/></c:if>
                                <c:if test="${not empty filter.maxPrice}"><c:param name="maxPrice" value="${filter.maxPrice}"/></c:if>
                                <c:param name="sort" value="name_asc"/>
                            </c:url>
                            <a class="chip ${filter.sort == 'name_asc' ? 'is-active' : ''}" href="${sortNameAscUrl}">Tên A–Z</a>
                        </div>
                    </div>
                </div>

                <c:choose>
                    <c:when test="${not empty page.items}">
                        <div class="grid grid-3">
                            <c:forEach var="product" items="${page.items}">
                                <c:url var="productUrl" value="/product">
                                    <c:param name="slug" value="${product.slug}"/>
                                </c:url>
                                <article class="product-card">
                                    <a class="product-media tone-pearl" href="${productUrl}">
                                        <c:choose>
                                            <c:when test="${not empty product.primaryImageUrl}">
                                                <img src="<c:url value='${product.primaryImageUrl}'/>" alt="<c:out value='${product.name}'/>" loading="lazy">
                                            </c:when>
                                            <c:otherwise>
                                                <div class="product-media-placeholder"><span>LUNEA</span></div>
                                            </c:otherwise>
                                        </c:choose>
                                        <c:if test="${not product.inStock}">
                                            <span class="badge badge-warning product-stock-badge">Tạm hết hàng</span>
                                        </c:if>
                                    </a>
                                    <div class="product-body">
                                        <div class="product-meta">
                                            <span class="product-brand"><c:out value="${product.brandName}"/></span>
                                            <span class="product-category-tag"><c:out value="${product.categoryName}"/></span>
                                        </div>
                                        <h3 class="product-title">
                                            <a href="${productUrl}"><c:out value="${product.name}"/></a>
                                        </h3>
                                        <div class="product-footer">
                                            <span class="price-text">
                                                <c:choose>
                                                    <c:when test="${empty product.minPrice}">
                                                        Liên hệ
                                                    </c:when>
                                                    <c:when test="${product.hasPriceRange}">
                                                        <fmt:formatNumber value="${product.minPrice}" pattern="#,##0"/> đ
                                                        –
                                                        <fmt:formatNumber value="${product.maxPrice}" pattern="#,##0"/> đ
                                                    </c:when>
                                                    <c:otherwise>
                                                        <fmt:formatNumber value="${product.minPrice}" pattern="#,##0"/> đ
                                                    </c:otherwise>
                                                </c:choose>
                                            </span>
                                            <a class="btn btn-outline btn-sm btn-block" href="${productUrl}">Xem chi tiết</a>
                                        </div>
                                    </div>
                                </article>
                            </c:forEach>
                        </div>

                        <jsp:include page="/WEB-INF/views/fragments/pagination.jsp"/>
                    </c:when>
                    <c:when test="${page.totalItems > 0 and page.page > page.totalPages}">
                        <div class="empty-state">
                            <h3>Trang không có sản phẩm</h3>
                            <p class="text-secondary">
                                Trang ${page.page} vượt quá tổng số ${page.totalPages} trang hiện có.
                            </p>
                            <c:url var="firstPageUrl" value="/products">
                                <c:if test="${not empty filter.keyword}"><c:param name="keyword" value="${filter.keyword}"/></c:if>
                                <c:if test="${not empty filter.categoryId}"><c:param name="categoryId" value="${filter.categoryId}"/></c:if>
                                <c:if test="${not empty filter.brandId}"><c:param name="brandId" value="${filter.brandId}"/></c:if>
                                <c:if test="${not empty filter.skinTypeId}"><c:param name="skinTypeId" value="${filter.skinTypeId}"/></c:if>
                                <c:if test="${not empty filter.minPrice}"><c:param name="minPrice" value="${filter.minPrice}"/></c:if>
                                <c:if test="${not empty filter.maxPrice}"><c:param name="maxPrice" value="${filter.maxPrice}"/></c:if>
                                <c:if test="${not empty filter.sort and filter.sort != 'newest'}"><c:param name="sort" value="${filter.sort}"/></c:if>
                                <c:param name="page" value="1"/>
                            </c:url>
                            <a class="btn btn-primary" href="${firstPageUrl}">Quay về trang 1</a>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="empty-state">
                            <h3>Chưa tìm thấy sản phẩm phù hợp</h3>
                            <p class="text-secondary">
                                Hãy thử thay đổi từ khóa, mở rộng khoảng giá hoặc xóa bớt tiêu chí lọc.
                            </p>
                            <a class="btn btn-primary" href="<c:url value='/products'/>">Xem tất cả sản phẩm</a>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </section>
</t:layout>
