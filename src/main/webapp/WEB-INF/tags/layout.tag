<%@ tag pageEncoding="UTF-8" %>
<%@ attribute name="title" required="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${title}"/> | LUNEA</title>
    <link rel="stylesheet" href="<c:url value='/assets/css/app.css'/>">
</head>
<body>
    <%@ include file="/WEB-INF/views/fragments/header.jspf" %>
    <main class="container">
        <c:if test="${not empty flash}">
            <p class="notice" role="status"><c:out value="${flash.message}"/></p>
        </c:if>
        <jsp:doBody/>
    </main>
    <%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
    <script src="<c:url value='/assets/js/app.js'/>"></script>
</body>
</html>
