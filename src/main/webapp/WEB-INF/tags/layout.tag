<%@ tag pageEncoding="UTF-8" %>
<%@ attribute name="title" required="true" %>
<%@ attribute name="extraCss" required="false" %>
<%@ attribute name="extraJs" required="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${title}"/> | LUNEA</title>
    <link rel="stylesheet" href="<c:url value='/assets/css/app.css'/>">
    <c:if test="${not empty extraCss}">
        <link rel="stylesheet" href="<c:url value='${extraCss}'/>">
    </c:if>
</head>
<body>
    <%@ include file="/WEB-INF/views/fragments/header.jspf" %>
    <main class="container">
        <c:if test="${not empty flash}">
            <p class="notice notice-${flash.type}" role="status"><c:out value="${flash.message}"/></p>
        </c:if>
        <jsp:doBody/>
    </main>
    <%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
    <script src="<c:url value='/assets/js/app.js'/>"></script>
    <c:if test="${not empty extraJs}">
        <script src="<c:url value='${extraJs}'/>"></script>
    </c:if>
</body>
</html>
