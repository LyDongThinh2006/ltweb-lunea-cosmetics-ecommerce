<%@ tag pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="var" required="true" rtexprvalue="false" %>
<%@ attribute name="filter" required="true" type="com.lunea.dto.ProductFilterDTO" %>
<%@ attribute name="pageNumber" required="false" %>
<%@ attribute name="omit" required="false" %>
<%@ variable name-from-attribute="var" alias="url" scope="AT_END" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:url var="url" value="/products">
    <c:if test="${omit ne 'keyword' and not empty filter.keyword}"><c:param name="keyword" value="${filter.keyword}"/></c:if>
    <c:if test="${omit ne 'categoryId' and not empty filter.categoryId}"><c:param name="categoryId" value="${filter.categoryId}"/></c:if>
    <c:if test="${omit ne 'brandId' and not empty filter.brandId}"><c:param name="brandId" value="${filter.brandId}"/></c:if>
    <c:if test="${omit ne 'skinTypeId' and not empty filter.skinTypeId}"><c:param name="skinTypeId" value="${filter.skinTypeId}"/></c:if>
    <c:if test="${omit ne 'minPrice' and not empty filter.minPrice}"><c:param name="minPrice" value="${filter.minPrice}"/></c:if>
    <c:if test="${omit ne 'maxPrice' and not empty filter.maxPrice}"><c:param name="maxPrice" value="${filter.maxPrice}"/></c:if>
    <c:if test="${filter.sort ne 'newest'}"><c:param name="sort" value="${filter.sort}"/></c:if>
    <c:param name="pageSize" value="${filter.pageSize}"/>
    <c:if test="${pageNumber gt 1}"><c:param name="page" value="${pageNumber}"/></c:if>
</c:url>
