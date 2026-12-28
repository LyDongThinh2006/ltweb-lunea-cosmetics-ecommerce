<%@ tag pageEncoding="UTF-8" %>
<%@ attribute name="options" required="false" type="java.util.List" %>
<%@ attribute name="parameter" required="true" %>
<%@ attribute name="fallback" required="true" %>
<%@ attribute name="fallbackLabel" required="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:choose>
    <c:when test="${not empty options}">
        <c:forEach var="option" items="${options}">
            <a href="<c:url value='/products'><c:param name='${parameter}' value='${option.id}'/></c:url>"><c:out value="${option.name}"/></a>
        </c:forEach>
    </c:when>
    <c:otherwise><a href="<c:url value='${fallback}'/>"><c:out value="${fallbackLabel}"/></a></c:otherwise>
</c:choose>
