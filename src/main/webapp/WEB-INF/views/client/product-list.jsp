<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Sản phẩm" activeNav="products" extraCss="/assets/css/catalog.css" extraJs="/assets/js/catalog.js">
    <c:set var="wishlistReturn" value="/products"/>
    <c:if test="${not empty pageContext.request.queryString}">
        <c:set var="wishlistReturn" value="/products?${pageContext.request.queryString}"/>
    </c:if>
    <fmt:setLocale value="vi_VN"/>
    <section class="container catalog-page" aria-labelledby="catalog-title">
        <nav class="cart-breadcrumb" aria-label="Đường dẫn">
            <a href="<c:url value='/home'/>">Trang chủ</a><span aria-hidden="true">/</span>
            <span aria-current="page">Sản phẩm</span>
        </nav>
        <h1 id="catalog-title">Sản phẩm</h1>
        <div class="catalog-layout">
            <details class="catalog-filters" data-catalog-filters data-has-errors="${not empty errors or filter.priceRangeInvalid}" open>
                <summary>Bộ lọc và sắp xếp</summary>
                <form class="catalog-filter-form" method="get" action="<c:url value='/products'/>">
                    <input type="hidden" name="pageSize" value="${filter.pageSize}">
                    <label for="filter-keyword">Từ khóa</label>
                    <input class="form-control" id="filter-keyword" name="keyword" type="search" maxlength="120"
                           value="${fn:escapeXml(param.keyword)}">
                    <label for="filter-category">Danh mục</label>
                    <select class="form-select" id="filter-category" name="categoryId">
                        <option value="">Tất cả danh mục</option>
                        <c:forEach var="option" items="${categories}">
                            <option value="${option.id}" ${param.categoryId eq option.id.toString() ? 'selected' : ''}>
                                <c:out value="${option.name}"/>
                            </option>
                        </c:forEach>
                    </select>
                    <label for="filter-brand">Thương hiệu</label>
                    <select class="form-select" id="filter-brand" name="brandId">
                        <option value="">Tất cả thương hiệu</option>
                        <c:forEach var="option" items="${brands}">
                            <option value="${option.id}" ${param.brandId eq option.id.toString() ? 'selected' : ''}>
                                <c:out value="${option.name}"/>
                            </option>
                        </c:forEach>
                    </select>
                    <label for="filter-skin">Loại da</label>
                    <select class="form-select" id="filter-skin" name="skinTypeId">
                        <option value="">Tất cả loại da</option>
                        <c:forEach var="option" items="${skinTypes}">
                            <option value="${option.id}" ${param.skinTypeId eq option.id.toString() ? 'selected' : ''}>
                                <c:out value="${option.name}"/>
                            </option>
                        </c:forEach>
                    </select>
                    <fieldset class="catalog-price-range">
                        <legend>Khoảng giá (₫)</legend>
                        <div>
                            <label for="filter-min">Từ</label>
                            <input class="form-control" id="filter-min" name="minPrice" inputmode="numeric"
                                   maxlength="13" pattern="[0-9]{1,13}" value="${fn:escapeXml(param.minPrice)}">
                        </div>
                        <div>
                            <label for="filter-max">Đến</label>
                            <input class="form-control" id="filter-max" name="maxPrice" inputmode="numeric"
                                   maxlength="13" pattern="[0-9]{1,13}" value="${fn:escapeXml(param.maxPrice)}">
                        </div>
                    </fieldset>
                    <label for="filter-sort">Sắp xếp</label>
                    <select class="form-select" id="filter-sort" name="sort">
                        <option value="newest" ${filter.sort eq 'newest' ? 'selected' : ''}>Mới nhất</option>
                        <option value="price_asc" ${filter.sort eq 'price_asc' ? 'selected' : ''}>Giá tăng dần</option>
                        <option value="price_desc" ${filter.sort eq 'price_desc' ? 'selected' : ''}>Giá giảm dần</option>
                        <option value="name_asc" ${filter.sort eq 'name_asc' ? 'selected' : ''}>Tên A–Z</option>
                    </select>
                    <button class="btn btn-primary" type="submit">Áp dụng</button>
                    <a class="btn btn-outline" href="<c:url value='/products'/>">Xóa bộ lọc</a>
                </form>
            </details>
            <section class="catalog-results" aria-labelledby="results-title">
                <h2 id="results-title">Kết quả</h2>
                <c:choose>
                    <c:when test="${not empty errors}">
                        <ul class="catalog-errors" role="alert">
                            <c:forEach var="error" items="${errors}"><li><c:out value="${error.value}"/></li></c:forEach>
                        </ul>
                    </c:when>
                    <c:otherwise>
                        <c:if test="${filter.priceRangeInvalid}">
                            <p class="alert alert-danger" role="alert">Giá tối đa phải lớn hơn hoặc bằng giá tối thiểu.</p>
                        </c:if>
                        <p class="text-secondary"><c:out value="${page.totalItems}"/> sản phẩm<c:if
                            test="${not empty filter.keyword}"> cho “<c:out value="${filter.keyword}"/>”</c:if>.</p>
                        <c:if test="${not empty chips}">
                            <ul class="catalog-chips" aria-label="Bộ lọc đang áp dụng">
                                <c:forEach var="chip" items="${chips}">
                                    <t:catalog-url var="removeUrl" filter="${filter}" omit="${chip.key}"/>
                                    <li><a class="btn btn-outline btn-sm" href="<c:out value='${removeUrl}'/>"
                                           aria-label="Bỏ bộ lọc <c:out value='${chip.value}'/>"><c:out value="${chip.value}"/> ×</a></li>
                                </c:forEach>
                            </ul>
                        </c:if>
                        <c:choose>
                            <c:when test="${empty page.items}">
                                <div class="empty-state">
                                    <p>${page.totalItems eq 0 ? 'Không có sản phẩm phù hợp.' : 'Không có sản phẩm ở trang này.'}</p>
                                    <t:catalog-url var="firstPageUrl" filter="${filter}"/>
                                    <c:url var="allProductsUrl" value="/products"/>
                                    <a class="btn btn-outline" href="<c:out value='${page.totalItems eq 0 ? allProductsUrl : firstPageUrl}'/>">
                                        ${page.totalItems eq 0 ? 'Xem tất cả sản phẩm' : 'Về trang đầu'}
                                    </a>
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
