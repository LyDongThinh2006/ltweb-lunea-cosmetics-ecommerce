<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Trang chủ" activeNav="home" extraCss="/assets/css/catalog.css">
    <c:set var="wishlistReturn" value="/home"/>
    <fmt:setLocale value="vi_VN"/>
    <section class="container catalog-home" aria-labelledby="home-title">
        <div class="hero-banner catalog-hero">
            <div class="hero-copy">
                <h1 class="display-title" id="home-title">Vẻ đẹp dịu dàng, tỏa sáng mỗi ngày.</h1>
                <p class="hero-lead">Khám phá mỹ phẩm và chọn sản phẩm cho từng bước chăm sóc da.</p>
                <div class="hero-actions">
                    <a class="btn btn-primary btn-lg" href="<c:url value='/products'/>">Khám phá sản phẩm</a>
                    <a class="btn btn-secondary btn-lg" href="#skin-types">Chọn theo loại da</a>
                </div>
            </div>
            <img src="<c:url value='/assets/images/auth-editorial.svg'/>" width="650" height="520"
                 alt="Minh họa bộ mỹ phẩm trên bệ tròn dưới ánh trăng">
        </div>

        <c:if test="${not empty featuredCategories}">
            <section class="catalog-home-section" aria-labelledby="categories-title">
                <h2 id="categories-title">Mua sắm theo danh mục</h2>
                <ul class="catalog-group-grid">
                    <c:forEach var="option" items="${featuredCategories}" end="7">
                        <li><a class="category-card" href="<c:url value='/products'><c:param name='categoryId' value='${option.id}'/></c:url>">
                            <c:out value="${option.name}"/>
                        </a></li>
                    </c:forEach>
                </ul>
            </section>
        </c:if>

        <section class="catalog-home-section" aria-labelledby="recent-title">
            <div class="section-header">
                <h2 id="recent-title">Sản phẩm mới</h2>
                <a class="btn btn-outline" href="<c:url value='/products'><c:param name='sort' value='newest'/></c:url>">Xem tất cả</a>
            </div>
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
            <h2 id="skin-types-title">Gợi ý theo loại da</h2>
            <c:choose>
                <c:when test="${empty skinTypes}">
                    <p class="text-secondary">Các nhóm loại da đang được cập nhật.</p>
                </c:when>
                <c:otherwise>
                    <ul class="catalog-group-grid">
                        <c:forEach var="option" items="${skinTypes}" end="7">
                            <li><a class="skin-card" href="<c:url value='/products'><c:param name='skinTypeId' value='${option.id}'/></c:url>">
                                <c:out value="${option.name}"/>
                            </a></li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>
        </section>

        <section class="story-banner catalog-home-section" id="commitments" aria-labelledby="commitments-title">
            <div>
                <h2 id="commitments-title">Thông tin để chọn mỹ phẩm</h2>
                <p>Tra cứu thành phần, cách dùng và dung tích trên trang chi tiết sản phẩm.</p>
                <a class="btn btn-outline" href="<c:url value='/products'/>">Xem sản phẩm</a>
            </div>
            <img src="<c:url value='/assets/images/auth-editorial.svg'/>" width="650" height="520" loading="lazy" alt="">
        </section>

        <c:if test="${not empty brands}">
            <section class="catalog-home-section" aria-labelledby="brands-title">
                <h2 id="brands-title">Thương hiệu</h2>
                <ul class="catalog-group-grid">
                    <c:forEach var="option" items="${brands}" end="7">
                        <li><a class="category-card" href="<c:url value='/products'><c:param name='brandId' value='${option.id}'/></c:url>">
                            <c:out value="${option.name}"/>
                        </a></li>
                    </c:forEach>
                </ul>
            </section>
        </c:if>

        <section class="catalog-home-section" id="about-lunea" aria-labelledby="about-title">
            <h2 id="about-title">Về LUNEA</h2>
            <p class="text-secondary">LUNEA giúp bạn tìm hiểu và chọn mỹ phẩm theo loại da, thành phần và nhu cầu chăm sóc.</p>
        </section>
    </section>
</t:layout>
