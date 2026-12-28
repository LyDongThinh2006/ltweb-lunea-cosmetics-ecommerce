<%@ tag pageEncoding="UTF-8" %>
<%@ attribute name="legend" required="true" %>
<%@ attribute name="name" required="true" %>
<%@ attribute name="selectedValue" required="false" %>
<%@ attribute name="options" required="true" type="java.util.List" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<fieldset class="catalog-filter-group">
    <legend><c:out value="${legend}"/></legend>
    <label><input type="radio" name="${name}" value="" ${empty selectedValue ? 'checked' : ''}> Tất cả</label>
    <c:forEach var="option" items="${options}">
        <label>
            <input type="radio" name="${name}" value="${option.id}" ${selectedValue eq option.id.toString() ? 'checked' : ''}>
            <c:out value="${option.name}"/>
        </label>
    </c:forEach>
</fieldset>
