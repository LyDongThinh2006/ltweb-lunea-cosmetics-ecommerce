<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Sản phẩm" activeNav="products" extraCss="/assets/css/catalog.css?v=catalog-filters" extraJs="/assets/js/catalog.js?v=catalog-filters">
    <c:set var="wishlistReturn" value="/products"/>
    <c:if test="${not empty pageContext.request.queryString}">
        <c:set var="wishlistReturn" value="/products?${pageContext.request.queryString}"/>
    </c:if>
    <c:set var="invalidPriceRange" value="${empty errors and filter.priceRangeInvalid}"/>
    <fmt:setLocale value="vi_VN"/>
    <section class="container catalog-page" aria-labelledby="catalog-title">
        <nav class="cart-breadcrumb" aria-label="Đường dẫn">
            <a href="<c:url value='/home'/>">Trang chủ</a><span aria-hidden="true">/</span>
            <span aria-current="page">Sản phẩm</span>
        </nav>
        <div class="catalog-list-title">
            <span class="storefront-kicker">THE BEAUTY SHELF</span>
            <h1 id="catalog-title" class="catalog-title"><c:choose>
                <c:when test="${not empty filter.keyword}">Kết quả cho “<c:out value="${filter.keyword}"/>”</c:when>
                <c:otherwise>Tất cả sản phẩm</c:otherwise>
            </c:choose></h1>
            <p>Khám phá mỹ phẩm phù hợp với làn da và phong cách của bạn.</p>
        </div>
        <c:if test="${invalidPriceRange}">
            <p id="catalog-price-error" class="alert alert-danger catalog-price-error" role="alert" tabindex="-1">
                Giá tối đa phải lớn hơn hoặc bằng giá tối thiểu.
            </p>
        </c:if>
        <div class="catalog-layout">
            <details class="catalog-filters" data-catalog-filters data-has-errors="${not empty errors or filter.priceRangeInvalid}" open>
                <summary>Bộ lọc</summary>
                <div class="catalog-filter-panel" data-filter-panel>
                    <div class="catalog-filter-heading">
                        <h2 id="filter-heading">Bộ lọc</h2>
                        <a href="<c:url value='/products'/>">Xóa lọc</a>
                    </div>
                    <form id="catalog-filters-form" class="catalog-filter-form" method="get" action="<c:url value='/products'/>">
                        <input type="hidden" name="pageSize" value="${filter.pageSize}">
                        <input type="hidden" name="keyword" value="${fn:escapeXml(param.keyword)}">
                        <t:catalog-filter-group legend="Danh mục" name="categoryId" selectedValue="${param.categoryId}" options="${categories}"/>
                        <t:catalog-filter-group legend="Thương hiệu" name="brandId" selectedValue="${param.brandId}" options="${brands}"/>
                        <t:catalog-filter-group legend="Loại da" name="skinTypeId" selectedValue="${param.skinTypeId}" options="${skinTypes}"/>
                    <fieldset class="catalog-price-range">
                        <legend>Khoảng giá (₫)</legend>
                        <div>
                            <label for="filter-min">Từ</label>
                            <input class="form-control" id="filter-min" name="minPrice" inputmode="numeric"
                                   maxlength="13" pattern="[0-9]{1,13}" value="${fn:escapeXml(param.minPrice)}"
                                   <c:if test="${invalidPriceRange}">aria-invalid="true" aria-describedby="catalog-price-error"</c:if>>
                        </div>
                        <div>
                            <label for="filter-max">Đến</label>
                            <input class="form-control" id="filter-max" name="maxPrice" inputmode="numeric"
                                   maxlength="13" pattern="[0-9]{1,13}" value="${fn:escapeXml(param.maxPrice)}"
                                   <c:if test="${invalidPriceRange}">aria-invalid="true" aria-describedby="catalog-price-error"</c:if>>
                        </div>
                    </fieldset>
                        <button class="btn btn-primary storefront-button" type="submit">Áp dụng</button>
                    </form>
                </div>
            </details>
            <dialog class="catalog-filter-drawer" aria-labelledby="filter-heading">
                <button class="storefront-action catalog-drawer-close" type="button" data-filter-close aria-label="Đóng bộ lọc">
                    <t:storefront-icon name="close" size="20"/>
                </button>
            </dialog>
            <section class="catalog-results" aria-labelledby="results-title" ${invalidPriceRange ? 'hidden' : ''}>
                <h2 id="results-title" class="sr-only">Kết quả</h2>
                <c:choose>
                    <c:when test="${not empty errors}">
                        <ul class="catalog-errors" role="alert">
                            <c:forEach var="error" items="${errors}"><li><c:out value="${error.value}"/></li></c:forEach>
                        </ul>
                    </c:when>
                    <c:otherwise>
                        <div class="catalog-toolbar">
                            <p class="text-secondary"><c:out value="${page.totalItems}"/> sản phẩm</p>
                            <button class="btn btn-outline storefront-button" type="button" data-filter-open
                                    aria-haspopup="dialog" hidden>Bộ lọc</button>
                            <div class="catalog-sort">
                                <label for="filter-sort">Sắp xếp</label>
                                <select class="form-select" id="filter-sort" name="sort" form="catalog-filters-form" data-catalog-sort>
                                    <option value="newest" ${filter.sort eq 'newest' ? 'selected' : ''}>Mới nhất</option>
                                    <option value="price_asc" ${filter.sort eq 'price_asc' ? 'selected' : ''}>Giá tăng dần</option>
                                    <option value="price_desc" ${filter.sort eq 'price_desc' ? 'selected' : ''}>Giá giảm dần</option>
                                    <option value="name_asc" ${filter.sort eq 'name_asc' ? 'selected' : ''}>Tên A–Z</option>
                                </select>
                            </div>
                        </div>
                        <c:if test="${not empty chips}">
                            <ul class="catalog-chips" aria-label="Bộ lọc đang áp dụng">
                                <c:forEach var="chip" items="${chips}">
                                    <t:catalog-url var="removeUrl" filter="${filter}" omit="${chip.key}"/>
                                    <li><a class="btn btn-secondary btn-sm" href="<c:out value='${removeUrl}'/>"
                                           aria-label="Bỏ bộ lọc <c:out value='${chip.value}'/>"><c:out value="${chip.value}"/> ×</a></li>
                                </c:forEach>
                            </ul>
                        </c:if>
                        <c:choose>
                            <c:when test="${empty page.items}">
                                <div class="empty-state catalog-empty">
                                    <img src="<c:url value='/assets/images/lunea-mark.svg'/>" width="48" height="48" alt="">
                                    <c:choose>
                                        <c:when test="${page.totalItems gt 0}">
                                            <h3>Không có sản phẩm ở trang này</h3>
                                            <t:catalog-url var="firstPageUrl" filter="${filter}"/>
                                            <a class="btn btn-primary" href="<c:out value='${firstPageUrl}'/>">Về trang đầu</a>
                                        </c:when>
                                        <c:when test="${not empty chips}">
                                            <h3>Không tìm thấy sản phẩm</h3>
                                            <p>Thử một từ khóa khác hoặc xóa bộ lọc để quay về danh mục.</p>
                                            <a class="btn btn-primary" href="<c:url value='/products'/>">Xóa bộ lọc</a>
                                        </c:when>
                                        <c:otherwise>
                                            <h3>Danh mục đang được cập nhật</h3>
                                            <a class="btn btn-primary" href="<c:url value='/home'/>">Về trang chủ</a>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="catalog-grid">
                                    <c:forEach var="product" items="${page.items}">
                                        <%@ include file="/WEB-INF/views/fragments/product-card.jspf" %>
                                    </c:forEach>
                                </div>
                                <c:if test="${page.totalPages gt 1}">
                                    <nav class="pagination catalog-pagination" aria-label="Phân trang sản phẩm">
                                        <c:if test="${filter.page gt 1}">
                                            <t:catalog-url var="previousUrl" filter="${filter}" pageNumber="${filter.page - 1}"/>
                                            <a class="btn btn-outline" rel="prev" href="<c:out value='${previousUrl}'/>">Trang trước</a>
                                        </c:if>
                                        <span aria-current="page">Trang ${filter.page} / ${page.totalPages}</span>
                                        <c:if test="${filter.page lt page.totalPages}">
                                            <t:catalog-url var="nextUrl" filter="${filter}" pageNumber="${filter.page + 1}"/>
                                            <a class="btn btn-outline" rel="next" href="<c:out value='${nextUrl}'/>">Trang sau</a>
                                        </c:if>
                                    </nav>
                                </c:if>
                            </c:otherwise>
                        </c:choose>
                    </c:otherwise>
                </c:choose>
            </section>
        </div>
    </section>
</t:layout>
