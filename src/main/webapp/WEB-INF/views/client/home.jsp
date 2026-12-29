<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Trang chủ" activeNav="home" extraCss="/assets/css/catalog.css">
    <c:set var="wishlistReturn" value="/home"/>
    <fmt:setLocale value="vi_VN"/>
    <c:url var="catalogUrl" value="/products"/>
    <div class="container catalog-home">
        <section class="catalog-hero" aria-labelledby="home-title">
            <div class="hero-copy">
                <span class="storefront-kicker">MOONLIT BEAUTY / 01</span>
                <h1 id="home-title">Vẻ đẹp dịu dàng,<br>tỏa sáng mỗi ngày.</h1>
                <p>Khám phá những lựa chọn chăm sóc da và trang điểm, dành riêng cho nhịp sống và vẻ đẹp của bạn.</p>
                <a class="btn btn-primary storefront-button" href="${catalogUrl}">
                    Khám phá ngay <t:storefront-icon name="arrow" size="18"/>
                </a>
            </div>
            <div class="catalog-hero-image">
                <%@ include file="/assets/images/auth-editorial.svg" %>
            </div>
        </section>

        <section class="catalog-home-section" aria-labelledby="categories-title">
            <t:storefront-section-heading id="categories-title" kicker="01 / THE BEAUTY SHELF"
                heading="Mua sắm theo danh mục" description="Tìm từng bước trong chu trình chăm sóc và làm đẹp."/>
            <c:choose>
                <c:when test="${empty featuredCategories}">
                    <p class="text-secondary">Danh mục đang được cập nhật.</p>
                </c:when>
                <c:otherwise>
                    <ul class="catalog-group-grid catalog-category-grid">
                        <c:forEach var="option" items="${featuredCategories}" end="7">
                            <c:choose>
                                <c:when test="${fn:containsIgnoreCase(option.name, 'chống nắng')}"><c:set var="categoryArt" value="sunscreen-moon-blue"/></c:when>
                                <c:when test="${fn:containsIgnoreCase(option.name, 'dưỡng')}"><c:set var="categoryArt" value="cream-pearl"/></c:when>
                                <c:when test="${fn:containsIgnoreCase(option.name, 'trang điểm')}"><c:set var="categoryArt" value="lip-rose-mist"/></c:when>
                                <c:otherwise><c:set var="categoryArt" value="serum-lavender"/></c:otherwise>
                            </c:choose>
                            <li>
                                <a href="<c:url value='/products'><c:param name='categoryId' value='${option.id}'/></c:url>">
                                    <img src="<c:url value='/assets/images/products/${categoryArt}.svg'/>"
                                         width="320" height="320" loading="lazy" alt="">
                                    <span><c:out value="${option.name}"/> <t:storefront-icon name="arrow" size="16"/></span>
                                </a>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>
        </section>

        <section class="catalog-home-section" aria-labelledby="recent-title">
            <t:storefront-section-heading id="recent-title" kicker="02 / THE LUNEA EDIT" heading="Sản phẩm nổi bật"
                description="Lựa chọn editorial từ danh mục hiện có." moreUrl="${catalogUrl}"/>
            <c:choose>
                <c:when test="${empty featuredProducts}">
                    <p class="text-secondary">Danh mục đang được cập nhật.</p>
                </c:when>
                <c:otherwise>
                    <div class="catalog-grid catalog-home-grid">
                        <c:forEach var="product" items="${featuredProducts}">
                            <%@ include file="/WEB-INF/views/fragments/product-card.jspf" %>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>

        <section class="catalog-home-section" id="skin-types" aria-labelledby="skin-types-title">
            <t:storefront-section-heading id="skin-types-title" kicker="03 / FIND YOUR FIT"
                heading="Mua sắm theo loại da" description="Khám phá sản phẩm theo loại da của bạn."/>
            <c:choose>
                <c:when test="${empty skinTypes}">
                    <p class="text-secondary">Các nhóm loại da đang được cập nhật.</p>
                </c:when>
                <c:otherwise>
                    <ul class="catalog-group-grid catalog-skin-grid">
                        <c:forEach var="option" items="${skinTypes}" end="7">
                            <li>
                                <a class="skin-card" href="<c:url value='/products'><c:param name='skinTypeId' value='${option.id}'/></c:url>">
                                    <t:storefront-icon name="moon" size="42"/>
                                    <strong><c:out value="${option.name}"/></strong>
                                    <span>Khám phá <t:storefront-icon name="arrow" size="15"/></span>
                                </a>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>
        </section>

        <section class="catalog-editorial catalog-home-section" id="commitments" aria-labelledby="commitments-title">
            <div class="catalog-hero-image">
                <img src="<c:url value='/assets/images/auth-editorial.svg'/>" width="650" height="520" loading="lazy" alt="">
            </div>
            <div class="catalog-editorial-copy">
                <span class="storefront-kicker">THE EVERYDAY RITUAL</span>
                <h2 id="commitments-title">Dịu dàng với làn da, mỗi ngày.</h2>
                <p>Từ làm sạch đến dưỡng ẩm, chọn sản phẩm phù hợp với thói quen chăm sóc của bạn.</p>
                <a class="btn btn-outline storefront-button"
                   href="<c:url value='/products'><c:param name='keyword' value='Tinh chất'/></c:url>">Khám phá tinh chất</a>
            </div>
        </section>

        <section class="catalog-home-section" aria-labelledby="discover-title">
            <t:storefront-section-heading id="discover-title" kicker="04 / DISCOVER MORE" heading="Khám phá sản phẩm"
                description="Thêm cảm hứng cho chu trình làm đẹp của riêng bạn." moreUrl="${catalogUrl}"/>
            <c:choose>
                <c:when test="${empty featuredProducts}">
                    <p class="text-secondary">Sản phẩm đang được cập nhật.</p>
                </c:when>
                <c:otherwise>
                    <div class="catalog-grid catalog-home-grid">
                        <c:forEach var="product" items="${featuredProducts}" end="3">
                            <%@ include file="/WEB-INF/views/fragments/product-card.jspf" %>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>

        <section class="catalog-home-section" aria-labelledby="brands-title">
            <t:storefront-section-heading id="brands-title" kicker="05 / BEAUTY BRANDS" heading="Thương hiệu"
                description="Khám phá những cái tên trong danh mục LUNEA."/>
            <c:choose>
                <c:when test="${empty brands}">
                    <p class="text-secondary">Thương hiệu đang được cập nhật.</p>
                </c:when>
                <c:otherwise>
                    <ul class="catalog-group-grid catalog-brand-grid">
                        <c:forEach var="option" items="${brands}" end="7">
                            <li>
                                <a href="<c:url value='/products'><c:param name='brandId' value='${option.id}'/></c:url>">
                                    <strong><c:out value="${option.name}"/></strong>
                                    <span>Khám phá thương hiệu</span>
                                </a>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>
        </section>

        <section class="catalog-about catalog-home-section" id="about-lunea" aria-labelledby="about-title">
            <t:storefront-icon name="moon" size="64"/>
            <span class="storefront-kicker">BEAUTY IN EVERY PHASE</span>
            <h2 id="about-title">Vẻ đẹp có nhiều giai đoạn.</h2>
            <p>LUNEA là không gian để bạn khám phá mỹ phẩm và tìm thấy lựa chọn phù hợp với làn da, phong cách và thói quen của riêng mình.</p>
            <a class="btn btn-ghost storefront-button" href="${catalogUrl}">
                Khám phá LUNEA <t:storefront-icon name="arrow" size="16"/>
            </a>
        </section>
    </div>
</t:layout>
