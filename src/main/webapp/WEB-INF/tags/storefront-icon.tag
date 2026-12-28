<%@ tag pageEncoding="UTF-8" %>
<%@ attribute name="name" required="true" %>
<%@ attribute name="size" required="true" type="java.lang.Integer" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<svg width="${size}" height="${size}" viewBox="0 0 ${name eq 'moon' ? '100 100' : '24 24'}"
     fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
    <use href="<c:url value='/assets/images/storefront-icons.svg?v=20261228'/>#${name}"/>
</svg>
