<%@ tag pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="productId" required="true" type="java.lang.Long" %>
<%@ attribute name="productName" required="true" type="java.lang.String" %>
<%@ attribute name="returnTo" required="true" type="java.lang.String" %>
<%@ attribute name="iconOnly" required="false" type="java.lang.Boolean" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:choose>
    <c:when test="${sessionScope.user.customer}">
        <c:set var="saved" value="${not empty requestScope.wishlistProductIds
                and requestScope.wishlistProductIds.contains(productId)}"/>
        <c:url var="action" value="${saved ? '/account/wishlist/remove' : '/account/wishlist/add'}"/>
        <form class="catalog-wishlist" method="post" action="${fn:escapeXml(action)}" data-submit-once>
            <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrfToken)}">
            <input type="hidden" name="productId" value="${productId}">
            <input type="hidden" name="returnUrl" value="${fn:escapeXml(returnTo)}">
            <button class="btn btn-outline btn-sm" type="submit" aria-pressed="${saved}"
                    aria-label="${saved ? 'Bỏ yêu thích' : 'Thêm vào yêu thích'} ${fn:escapeXml(productName)}">
                <c:choose>
                    <c:when test="${iconOnly}"><t:storefront-icon name="heart" size="20"/></c:when>
                    <c:otherwise>
                        <span aria-hidden="true">${saved ? '♥' : '♡'}</span>
                        ${saved ? 'Bỏ yêu thích' : 'Yêu thích'}
                    </c:otherwise>
                </c:choose>
            </button>
        </form>
    </c:when>
    <c:when test="${empty sessionScope.user}">
        <c:url var="login" value="/auth/login"><c:param name="returnUrl" value="${returnTo}"/></c:url>
        <a class="btn btn-outline btn-sm catalog-wishlist" href="${fn:escapeXml(login)}"
           aria-label="Đăng nhập để yêu thích ${fn:escapeXml(productName)}">
            <c:choose>
                <c:when test="${iconOnly}"><t:storefront-icon name="heart" size="20"/></c:when>
                <c:otherwise><span aria-hidden="true">♡</span> Yêu thích</c:otherwise>
            </c:choose>
        </a>
    </c:when>
</c:choose>
