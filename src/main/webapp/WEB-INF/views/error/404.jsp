<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Không tìm thấy trang">
    <h1>404 · Không tìm thấy trang</h1>
    <p>Trang bạn yêu cầu không tồn tại.</p>
    <a href="<c:url value='/home'/>">Về trang chủ</a>
</t:layout>
