<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${not empty page and page.totalPages > 1}">
    <nav class="pagination" aria-label="Phân trang danh sách sản phẩm">
        <%-- Nút trang trước --%>
        <c:choose>
            <c:when test="${page.hasPrevious}">
                <c:url var="prevUrl" value="/products">
                    <c:if test="${not empty filter.keyword}"><c:param name="keyword" value="${filter.keyword}"/></c:if>
                    <c:if test="${not empty filter.categoryId}"><c:param name="categoryId" value="${filter.categoryId}"/></c:if>
                    <c:if test="${not empty filter.brandId}"><c:param name="brandId" value="${filter.brandId}"/></c:if>
                    <c:if test="${not empty filter.skinTypeId}"><c:param name="skinTypeId" value="${filter.skinTypeId}"/></c:if>
                    <c:if test="${not empty filter.minPrice}"><c:param name="minPrice" value="${filter.minPrice}"/></c:if>
                    <c:if test="${not empty filter.maxPrice}"><c:param name="maxPrice" value="${filter.maxPrice}"/></c:if>
                    <c:if test="${not empty filter.sort and filter.sort != 'newest'}"><c:param name="sort" value="${filter.sort}"/></c:if>
                    <c:param name="page" value="${page.previousPage}"/>
                </c:url>
                <a class="page-link" href="${prevUrl}" aria-label="Trang trước">&lsaquo; Trước</a>
            </c:when>
            <c:otherwise>
                <span class="page-link is-disabled" aria-disabled="true">&lsaquo; Trước</span>
            </c:otherwise>
        </c:choose>

        <%-- Danh sách số trang (rút gọn bằng dấu ... khi có nhiều trang) --%>
        <c:forEach var="pageNum" begin="1" end="${page.totalPages}">
            <c:set var="showPage" value="${pageNum == 1 or pageNum == page.totalPages or (pageNum >= page.page - 2 and pageNum <= page.page + 2)}"/>
            <c:set var="showLeftDots" value="${pageNum == 2 and page.page > 4}"/>
            <c:set var="showRightDots" value="${pageNum == page.totalPages - 1 and page.page < page.totalPages - 3}"/>
            <c:choose>
                <c:when test="${showPage}">
                    <c:url var="pageUrl" value="/products">
                        <c:if test="${not empty filter.keyword}"><c:param name="keyword" value="${filter.keyword}"/></c:if>
                        <c:if test="${not empty filter.categoryId}"><c:param name="categoryId" value="${filter.categoryId}"/></c:if>
                        <c:if test="${not empty filter.brandId}"><c:param name="brandId" value="${filter.brandId}"/></c:if>
                        <c:if test="${not empty filter.skinTypeId}"><c:param name="skinTypeId" value="${filter.skinTypeId}"/></c:if>
                        <c:if test="${not empty filter.minPrice}"><c:param name="minPrice" value="${filter.minPrice}"/></c:if>
                        <c:if test="${not empty filter.maxPrice}"><c:param name="maxPrice" value="${filter.maxPrice}"/></c:if>
                        <c:if test="${not empty filter.sort and filter.sort != 'newest'}"><c:param name="sort" value="${filter.sort}"/></c:if>
                        <c:param name="page" value="${pageNum}"/>
                    </c:url>
                    <c:choose>
                        <c:when test="${pageNum == page.page}">
                            <span class="page-link is-active" aria-current="page">${pageNum}</span>
                        </c:when>
                        <c:otherwise>
                            <a class="page-link" href="${pageUrl}">${pageNum}</a>
                        </c:otherwise>
                    </c:choose>
                </c:when>
                <c:when test="${showLeftDots or showRightDots}">
                    <span class="page-ellipsis" aria-hidden="true">&hellip;</span>
                </c:when>
            </c:choose>
        </c:forEach>

        <%-- Nút trang sau --%>
        <c:choose>
            <c:when test="${page.hasNext}">
                <c:url var="nextUrl" value="/products">
                    <c:if test="${not empty filter.keyword}"><c:param name="keyword" value="${filter.keyword}"/></c:if>
                    <c:if test="${not empty filter.categoryId}"><c:param name="categoryId" value="${filter.categoryId}"/></c:if>
                    <c:if test="${not empty filter.brandId}"><c:param name="brandId" value="${filter.brandId}"/></c:if>
                    <c:if test="${not empty filter.skinTypeId}"><c:param name="skinTypeId" value="${filter.skinTypeId}"/></c:if>
                    <c:if test="${not empty filter.minPrice}"><c:param name="minPrice" value="${filter.minPrice}"/></c:if>
                    <c:if test="${not empty filter.maxPrice}"><c:param name="maxPrice" value="${filter.maxPrice}"/></c:if>
                    <c:if test="${not empty filter.sort and filter.sort != 'newest'}"><c:param name="sort" value="${filter.sort}"/></c:if>
                    <c:param name="page" value="${page.nextPage}"/>
                </c:url>
                <a class="page-link" href="${nextUrl}" aria-label="Trang sau">Sau &rsaquo;</a>
            </c:when>
            <c:otherwise>
                <span class="page-link is-disabled" aria-disabled="true">Sau &rsaquo;</span>
            </c:otherwise>
        </c:choose>
    </nav>
</c:if>
