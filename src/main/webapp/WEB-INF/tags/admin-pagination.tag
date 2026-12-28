<%@ tag pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="path" required="true" %>
<%@ attribute name="lowStock" required="false" type="java.lang.Boolean" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${pageNumber gt 1 or hasNext}">
    <nav class="form-actions" aria-label="Phân trang danh sách">
        <c:if test="${pageNumber gt 1}">
            <c:url var="firstPage" value="${path}">
                <c:if test="${lowStock}"><c:param name="lowStock" value="true"/></c:if>
            </c:url>
            <c:url var="previousPage" value="${path}">
                <c:param name="page" value="${pageNumber - 1}"/>
                <c:if test="${lowStock}"><c:param name="lowStock" value="true"/></c:if>
            </c:url>
            <c:if test="${pageNumber gt 2}">
                <a class="btn btn-outline btn-sm" href="<c:out value='${firstPage}'/>">Trang đầu</a>
            </c:if>
            <a class="btn btn-outline btn-sm" href="<c:out value='${previousPage}'/>">Trang trước</a>
        </c:if>
        <span aria-current="page">Trang <c:out value="${pageNumber}"/></span>
        <c:if test="${hasNext}">
            <c:url var="nextPage" value="${path}">
                <c:param name="page" value="${pageNumber + 1}"/>
                <c:if test="${lowStock}"><c:param name="lowStock" value="true"/></c:if>
            </c:url>
            <a class="btn btn-outline btn-sm" href="<c:out value='${nextPage}'/>">Trang sau</a>
        </c:if>
    </nav>
</c:if>
