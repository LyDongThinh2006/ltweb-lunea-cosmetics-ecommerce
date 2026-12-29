<%@ tag pageEncoding="UTF-8" %>
<%@ attribute name="title" required="true" %>
<%@ attribute name="admin" required="false" type="java.lang.Boolean" %>
<%@ attribute name="activeNav" required="false" type="java.lang.String" %>
<%@ attribute name="extraCss" required="false" %>
<%@ attribute name="extraJs" required="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="adminLayout" value="${admin}" scope="request"/>
<c:set var="activeNav" value="${activeNav}" scope="request"/>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${title}"/> | LUNEA</title>
    <link rel="icon" type="image/svg+xml" href="<c:url value='/assets/images/lunea-mark.svg'/>">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Be+Vietnam+Pro:wght@400;500;600;700&family=Playfair+Display:wght@400;500;600&display=swap">
    <link rel="stylesheet" href="<c:url value='/assets/css/app.css'/>">
    <c:if test="${not admin}">
        <link rel="stylesheet" href="<c:url value='/assets/css/storefront.css?v=20261228-2'/>">
    </c:if>
    <c:if test="${admin}">
        <link rel="stylesheet" href="<c:url value='/assets/css/admin-shell.css'/>">
    </c:if>
    <c:if test="${not empty extraCss}">
        <link rel="stylesheet" href="<c:url value='${extraCss}'/>">
    </c:if>
</head>
<body class="${admin ? 'is-admin-page' : 'is-client-page'}">
    <a class="skip-link" href="#main-content">Chuyển đến nội dung chính</a>

    <c:choose>
        <c:when test="${admin}">
            <div class="site-main admin-shell">
                <jsp:include page="/WEB-INF/views/fragments/admin-nav.jsp"/>
                <div class="admin-workspace">
                    <jsp:include page="/WEB-INF/views/fragments/header.jsp">
                        <jsp:param name="workspaceTitle" value="${title}"/>
                    </jsp:include>
                    <%@ include file="/WEB-INF/views/fragments/flash.jspf" %>
                    <main id="main-content" class="admin-content" tabindex="-1">
                        <jsp:doBody/>
                    </main>
                </div>
            </div>
        </c:when>
        <c:otherwise>
            <jsp:include page="/WEB-INF/views/fragments/header.jsp"/>
            <%@ include file="/WEB-INF/views/fragments/flash.jspf" %>
            <main id="main-content" class="site-main" tabindex="-1">
                <jsp:doBody/>
            </main>
            <jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
        </c:otherwise>
    </c:choose>

    <script src="<c:url value='/assets/js/app.js'/>" defer></script>
    <c:if test="${not empty extraJs}">
        <script src="<c:url value='${extraJs}'/>" defer></script>
    </c:if>
</body>
</html>
