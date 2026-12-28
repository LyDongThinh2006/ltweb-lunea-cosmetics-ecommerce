<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:choose>
<c:when test="${not adminLayout}">
    <%@ include file="storefront-footer.jspf" %>
</c:when>
<c:otherwise>
<footer class="site-footer">
    <div class="container footer-grid">
        <div class="footer-brand">
            <a class="brand-logo" href="<c:url value='/home'/>">
                <span class="brand-mark" aria-hidden="true">
                    <svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor">
                        <path d="M19.5 14.7A8.5 8.5 0 0 1 9.3 4.5a.75.75 0 0 0-.96-.9A9.5 9.5 0 1 0 20.4 15.66a.75.75 0 0 0-.9-.96Z"/>
                    </svg>
                </span>
                <span class="brand-wordmark">LUNEA</span>
            </a>
            <p class="footer-tagline">
                Vẻ đẹp dịu dàng, tỏa sáng. Dòng mỹ phẩm chăm sóc da tối giản, lành tính và phù hợp cho từng loại da.
            </p>
            <p class="footer-contact">Hotline: 1900 6868 · support@lunea.vn</p>
        </div>

        <c:if test="${empty sessionScope.user or sessionScope.user.customer}">
            <nav class="footer-col" aria-labelledby="footer-customer-heading">
                <h2 class="footer-heading" id="footer-customer-heading">Khách hàng</h2>
                <ul class="footer-links">
                    <li><a href="<c:url value='/cart'/>">Giỏ hàng</a></li>
                    <c:choose>
                        <c:when test="${sessionScope.user.customer}">
                            <li><a href="<c:url value='/account/orders'/>">Đơn hàng của tôi</a></li>
                            <li><a href="<c:url value='/account/profile'/>">Tài khoản cá nhân</a></li>
                            <li><a href="<c:url value='/account/wishlist'/>">Danh sách yêu thích</a></li>
                        </c:when>
                        <c:otherwise>
                            <li><a href="<c:url value='/auth/login'/>">Đăng nhập</a></li>
                            <li><a href="<c:url value='/auth/register'/>">Đăng ký</a></li>
                        </c:otherwise>
                    </c:choose>
                </ul>
            </nav>
        </c:if>

        <nav class="footer-col" aria-labelledby="footer-about-heading">
            <h2 class="footer-heading" id="footer-about-heading">Về LUNEA</h2>
            <ul class="footer-links">
                <li><a href="<c:url value='/home#about-lunea'/>">Câu chuyện thương hiệu</a></li>
                <li><a href="<c:url value='/home#commitments'/>">Cam kết thành phần</a></li>
                <li><a href="<c:url value='/products'><c:param name='sort' value='newest'/></c:url>">Sản phẩm mới</a></li>
                <li><a href="<c:url value='/products'><c:param name='sort' value='price_asc'/></c:url>">Giá tăng dần</a></li>
                <li><a href="<c:url value='/home#skin-types'/>">Gợi ý theo loại da</a></li>
            </ul>
        </nav>
    </div>

    <div class="footer-bottom">
        <div class="container footer-bottom-inner">
            <p>&copy; 2026 LUNEA Cosmetics.</p>
            <p class="footer-meta">Thanh toán COD &amp; chuyển khoản · Giao hàng toàn quốc</p>
        </div>
    </div>
</footer>
</c:otherwise>
</c:choose>
