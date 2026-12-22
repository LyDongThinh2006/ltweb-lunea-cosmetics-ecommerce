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
    <link rel="stylesheet" href="<c:url value='/assets/css/app.css'/>">
    <c:if test="${not empty extraCss}">
        <link rel="stylesheet" href="<c:url value='${extraCss}'/>">
    </c:if>
</head>
<body class="${admin ? 'is-admin-page' : 'is-client-page'}">
    <a class="skip-link" href="#main-content">Chuyển đến nội dung chính</a>

    <jsp:include page="/WEB-INF/views/fragments/header.jsp"/>

    <c:if test="${not empty requestScope.flash}">
        <div class="container flash-wrap">
            <div class="alert alert-${requestScope.flash.type}"
                 role="${requestScope.flash.type eq 'danger' ? 'alert' : 'status'}" data-alert>
                <span class="alert-text"><c:out value="${requestScope.flash.message}"/></span>
                <button type="button" class="alert-close" data-dismiss-alert aria-label="Đóng thông báo">&times;</button>
            </div>
        </div>
    </c:if>

    <c:choose>
        <c:when test="${admin}">
            <div class="site-main">
                <div class="container admin-shell">
                    <jsp:include page="/WEB-INF/views/fragments/admin-nav.jsp"/>
                    <main id="main-content" class="admin-content" tabindex="-1">
                        <jsp:doBody/>
                    </main>
                </div>
            </div>
        </c:when>
        <c:otherwise>
            <main id="main-content" class="site-main" tabindex="-1">
                <jsp:doBody/>
            </main>
        </c:otherwise>
    </c:choose>

    <jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

    <script src="<c:url value='/assets/js/app.js'/>" defer></script>
    <c:if test="${not empty extraJs}">
        <script src="<c:url value='${extraJs}'/>" defer></script>
    </c:if>
</body>
</html>
