<%@ tag pageEncoding="UTF-8" %>
<%@ attribute name="id" required="true" %>
<%@ attribute name="kicker" required="true" %>
<%@ attribute name="heading" required="true" %>
<%@ attribute name="description" required="true" %>
<%@ attribute name="moreUrl" required="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<div class="storefront-section-heading">
    <div>
        <span class="storefront-kicker"><c:out value="${kicker}"/></span>
        <h2 id="${id}"><c:out value="${heading}"/></h2>
        <p><c:out value="${description}"/></p>
    </div>
    <c:if test="${not empty moreUrl}">
        <a class="btn btn-ghost storefront-button" href="<c:out value='${moreUrl}'/>">
            Xem tất cả <t:storefront-icon name="arrow" size="16"/>
        </a>
    </c:if>
</div>
