<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Không có quyền truy cập">
    <h1>403 · Không có quyền truy cập</h1>
    <p>Bạn không có quyền thực hiện yêu cầu này.</p>
    <a href="<c:url value='/home'/>">Về trang chủ</a>
</t:layout>
