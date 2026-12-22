<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Trang chủ" activeNav="home">
    <section class="hero-section">
        <div class="container">
            <div class="hero-banner">
                <div class="hero-copy">
                    <p class="eyebrow">CHÀO MỪNG ĐẾN VỚI LUNEA</p>
                    <h1 class="display-title">Vẻ đẹp dịu dàng, tỏa sáng.</h1>
                    <p class="hero-lead">
                        Khám phá bộ sưu tập mỹ phẩm chăm sóc da lành tính, tối giản thành phần và tối ưu theo từng loại da của bạn.
                    </p>
                    <div class="hero-actions">
                        <a class="btn btn-primary btn-lg" href="<c:url value='/products'/>">Khám phá sản phẩm</a>
                        <a class="btn btn-secondary btn-lg" href="#skin-types">Chọn theo loại da</a>
                    </div>
                </div>
                <div class="hero-visual" aria-hidden="true">
                    <div class="lunar-emblem">
                        <svg width="48" height="48" viewBox="0 0 24 24" fill="currentColor">
                            <path d="M19.5 14.7A8.5 8.5 0 0 1 9.3 4.5a.75.75 0 0 0-.96-.9A9.5 9.5 0 1 0 20.4 15.66a.75.75 0 0 0-.9-.96Z"/>
                        </svg>
                        <p class="lunar-emblem-title">Lunar Glow Ritual</p>
                        <span class="caption">Dịu nhẹ · Minh bạch · Thuần khiết</span>
                    </div>
                </div>
            </div>
        </div>
    </section>

    <section class="section-sm">
        <div class="container">
            <div class="section-header">
                <div>
                    <p class="eyebrow">DANH MỤC NỔI BẬT</p>
                    <h2>Chăm da đúng bước mỗi ngày</h2>
                </div>
                <a class="btn btn-outline btn-sm" href="<c:url value='/products'/>">Xem tất cả</a>
            </div>

            <c:choose>
                <c:when test="${not empty featuredCategories}">
                    <div class="grid grid-4">
                        <c:forEach var="cat" items="${featuredCategories}" varStatus="st">
                            <c:url var="catUrl" value="/products">
                                <c:param name="categoryId" value="${cat.id}"/>
                            </c:url>
                            <c:set var="toneClass" value="${st.index % 4 == 0 ? 'tone-lavender' : (st.index % 4 == 1 ? 'tone-pearl' : (st.index % 4 == 2 ? 'tone-moon-blue' : 'tone-rose-mist'))}"/>
                            <a class="category-card" href="${catUrl}">
                                <div class="category-swatch ${toneClass}" aria-hidden="true">
                                    <span class="badge">Danh mục</span>
                                </div>
                                <h3 class="category-name"><c:out value="${cat.name}"/></h3>
                                <span class="caption">
                                    <c:out value="${not empty cat.description ? cat.description : 'Khám phá bộ sưu tập chính hãng tại LUNEA'}"/>
                                </span>
                            </a>
                        </c:forEach>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="grid grid-4">
                        <a class="category-card" href="<c:url value='/products'/>">
                            <div class="category-swatch tone-lavender" aria-hidden="true">
                                <span class="badge">Tinh chất</span>
                            </div>
                            <h3 class="category-name">Serum &amp; Ampoule</h3>
                            <span class="caption">Phục hồi và cấp ẩm chuyên sâu</span>
                        </a>
                        <a class="category-card" href="<c:url value='/products'/>">
                            <div class="category-swatch tone-pearl" aria-hidden="true">
                                <span class="badge">Dưỡng ẩm</span>
                            </div>
                            <h3 class="category-name">Kem dưỡng ẩm</h3>
                            <span class="caption">Khóa ẩm dịu nhẹ, không bết dính</span>
                        </a>
                        <a class="category-card" href="<c:url value='/products'/>">
                            <div class="category-swatch tone-moon-blue" aria-hidden="true">
                                <span class="badge">Bảo vệ</span>
                            </div>
                            <h3 class="category-name">Chống nắng</h3>
                            <span class="caption">Màng lọc phổ rộng thoáng nhẹ</span>
                        </a>
                        <a class="category-card" href="<c:url value='/products'/>">
                            <div class="category-swatch tone-rose-mist" aria-hidden="true">
                                <span class="badge">Trang điểm</span>
                            </div>
                            <h3 class="category-name">Son &amp; Má hồng</h3>
                            <span class="caption">Sắc màu tự nhiên, dưỡng mềm môi</span>
                        </a>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </section>

    <section class="section-sm">
        <div class="container">
            <div class="section-header">
                <div>
                    <p class="eyebrow">SẢN PHẨM ĐƯỢC YÊU THÍCH</p>
                    <h2>Lựa chọn hàng đầu tại LUNEA</h2>
                </div>
                <a class="btn btn-outline btn-sm" href="<c:url value='/products'><c:param name='sort' value='newest'/></c:url>">Xem thêm</a>
            </div>

            <c:choose>
                <c:when test="${not empty featuredProducts}">
                    <div class="grid grid-4">
                        <c:forEach var="product" items="${featuredProducts}">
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
                                    <span class="product-brand"><c:out value="${product.brandName}"/></span>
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
                </c:when>
                <c:otherwise>
                    <div class="grid grid-4">
                        <article class="product-card">
                            <div class="product-media tone-lavender">
                                <div class="product-media-placeholder"><span>Serum 30ml</span></div>
                            </div>
                            <div class="product-body">
                                <span class="product-brand">LUNEA LAB</span>
                                <h3 class="product-title">Tinh chất phục hồi Lavender B5</h3>
                                <div class="product-footer">
                                    <span class="price-text">380.000 đ</span>
                                    <a class="btn btn-outline btn-sm btn-block" href="<c:url value='/products'/>">Khám phá</a>
                                </div>
                            </div>
                        </article>
                        <article class="product-card">
                            <div class="product-media tone-pearl">
                                <div class="product-media-placeholder"><span>Cream 50g</span></div>
                            </div>
                            <div class="product-body">
                                <span class="product-brand">LUNEA LAB</span>
                                <h3 class="product-title">Kem dưỡng ẩm Pearl Barrier</h3>
                                <div class="product-footer">
                                    <span class="price-text">420.000 đ</span>
                                    <a class="btn btn-outline btn-sm btn-block" href="<c:url value='/products'/>">Khám phá</a>
                                </div>
                            </div>
                        </article>
                        <article class="product-card">
                            <div class="product-media tone-moon-blue">
                                <div class="product-media-placeholder"><span>SPF 50+</span></div>
                            </div>
                            <div class="product-body">
                                <span class="product-brand">LUNEA SUN</span>
                                <h3 class="product-title">Sữa chống nắng Moon Blue Aqua</h3>
                                <div class="product-footer">
                                    <span class="price-text">340.000 đ</span>
                                    <a class="btn btn-outline btn-sm btn-block" href="<c:url value='/products'/>">Khám phá</a>
                                </div>
                            </div>
                        </article>
                        <article class="product-card">
                            <div class="product-media tone-rose-mist">
                                <div class="product-media-placeholder"><span>Lip Tint</span></div>
                            </div>
                            <div class="product-body">
                                <span class="product-brand">LUNEA COLOR</span>
                                <h3 class="product-title">Son dưỡng có màu Rose Mist</h3>
                                <div class="product-footer">
                                    <span class="price-text">260.000 đ</span>
                                    <a class="btn btn-outline btn-sm btn-block" href="<c:url value='/products'/>">Khám phá</a>
                                </div>
                            </div>
                        </article>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </section>

    <section class="section section-surface" id="skin-types">
        <div class="container">
            <div class="section-header">
                <div>
                    <p class="eyebrow">CHĂM SÓC CÁ NHÂN HÓA</p>
                    <h2>Gợi ý theo loại da của bạn</h2>
                </div>
            </div>

            <c:choose>
                <c:when test="${not empty skinTypes}">
                    <div class="grid grid-4">
                        <c:forEach var="st" items="${skinTypes}" varStatus="idx">
                            <c:url var="skinUrl" value="/products">
                                <c:param name="skinTypeId" value="${st.id}"/>
                            </c:url>
                            <c:set var="dotTone" value="${idx.index % 4 == 0 ? 'tone-moon-blue' : (idx.index % 4 == 1 ? 'tone-lavender' : (idx.index % 4 == 2 ? 'tone-rose-mist' : 'tone-pearl'))}"/>
                            <a class="skin-card" href="${skinUrl}">
                                <span class="skin-card-dot ${dotTone}" aria-hidden="true"></span>
                                <h4><c:out value="${st.name}"/></h4>
                                <p class="body-14 text-secondary">
                                    <c:out value="${not empty st.description ? st.description : 'Sản phẩm chọn lọc dịu nhẹ, phù hợp cho nhu cầu chăm sóc làn da này.'}"/>
                                </p>
                            </a>
                        </c:forEach>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="grid grid-4">
                        <a class="skin-card" href="<c:url value='/products'/>">
                            <span class="skin-card-dot tone-moon-blue" aria-hidden="true"></span>
                            <h4>Da dầu &amp; mụn</h4>
                            <p class="body-14 text-secondary">Kết cấu gel mỏng nhẹ, kiểm soát bã nhờn và làm dịu lỗ chân lông.</p>
                        </a>
                        <a class="skin-card" href="<c:url value='/products'/>">
                            <span class="skin-card-dot tone-lavender" aria-hidden="true"></span>
                            <h4>Da khô</h4>
                            <p class="body-14 text-secondary">Tăng cường Ceramide và HA giúp cấp ẩm sâu suốt 24 giờ.</p>
                        </a>
                        <a class="skin-card" href="<c:url value='/products'/>">
                            <span class="skin-card-dot tone-rose-mist" aria-hidden="true"></span>
                            <h4>Da nhạy cảm</h4>
                            <p class="body-14 text-secondary">Không hương liệu, không cồn khô, an toàn cho hàng rào bảo vệ da.</p>
                        </a>
                        <a class="skin-card" href="<c:url value='/products'/>">
                            <span class="skin-card-dot tone-pearl" aria-hidden="true"></span>
                            <h4>Da hỗn hợp</h4>
                            <p class="body-14 text-secondary">Cân bằng ẩm vùng chữ U và giữ thoáng mịn vùng chữ T.</p>
                        </a>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </section>

    <section class="section-sm" id="commitments">
        <div class="container">
            <div class="trust-strip">
                <div class="trust-item">
                    <span class="badge">01</span>
                    <h3>Chính hãng 100%</h3>
                    <p>Nguồn gốc minh bạch từ các thương hiệu mỹ phẩm uy tín.</p>
                </div>
                <div class="trust-item">
                    <span class="badge">02</span>
                    <h3>Thành phần an toàn</h3>
                    <p>Công bố đầy đủ bảng thành phần và hướng dẫn sử dụng chi tiết.</p>
                </div>
                <div class="trust-item">
                    <span class="badge">03</span>
                    <h3>Đa dạng biến thể</h3>
                    <p>Dễ dàng chọn đúng dung tích, tông màu và theo dõi tồn kho thực tế.</p>
                </div>
                <div class="trust-item">
                    <span class="badge">04</span>
                    <h3>Thanh toán linh hoạt</h3>
                    <p>Hỗ trợ thanh toán khi nhận hàng (COD) và chuyển khoản xác nhận nhanh.</p>
                </div>
            </div>
        </div>
    </section>

    <section class="section-sm" id="about-lunea">
        <div class="container">
            <div class="story-banner">
                <div>
                    <p class="eyebrow">CÂU CHUYỆN LUNEA</p>
                    <h2>Tối giản từng bước chăm da, nâng niu vẻ đẹp tự nhiên</h2>
                    <p class="text-secondary">
                        Lấy cảm hứng từ ánh trăng dịu nhẹ, LUNEA mang đến trải nghiệm mua sắm mỹ phẩm rõ ràng, dễ hiểu và đáng tin cậy cho mọi làn da Việt.
                    </p>
                    <a class="btn btn-primary" href="<c:url value='/products'/>">Bắt đầu mua sắm</a>
                </div>
                <div class="story-highlights">
                    <div class="metric-box">
                        <p class="metric-value">100%</p>
                        <span class="caption">Sản phẩm công khai bảng thành phần</span>
                    </div>
                    <div class="metric-box">
                        <p class="metric-value">5+</p>
                        <span class="caption">Nhóm loại da được phân loại rõ ràng</span>
                    </div>
                    <div class="metric-box">
                        <p class="metric-value">24h</p>
                        <span class="caption">Xác nhận và đóng gói đơn nhanh chóng</span>
                    </div>
                    <div class="metric-box">
                        <p class="metric-value">AA</p>
                        <span class="caption">Giao diện tương phản rõ ràng, dễ đọc</span>
                    </div>
                </div>
            </div>
        </div>
    </section>
</t:layout>
