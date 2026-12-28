<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ attribute name="value" required="false" type="java.lang.Number" %>
<%@ attribute name="kind" required="false" %>
<fmt:setLocale value="vi-VN" scope="page"/>
<c:choose>
    <c:when test="${value == null}">—</c:when>
    <c:when test="${kind eq 'money'}"><fmt:formatNumber value="${value}" maxFractionDigits="0"/> ₫</c:when>
    <c:when test="${kind eq 'percent'}"><fmt:formatNumber value="${value}" maxFractionDigits="1"/>%</c:when>
    <c:otherwise><fmt:formatNumber value="${value}" maxFractionDigits="2"/></c:otherwise>
</c:choose>
