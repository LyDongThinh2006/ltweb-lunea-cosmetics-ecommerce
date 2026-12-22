<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Không có quyền truy cập">
    <div class="container">
        <section class="error-page" aria-labelledby="error-title">
            <p class="error-code">403</p>
            <h1 id="error-title">Không có quyền truy cập</h1>
            <p class="text-secondary">Bạn không có quyền thực hiện yêu cầu này hoặc phiên làm việc chưa đủ phân quyền.</p>
            <a class="btn btn-primary" href="<c:url value='/home'/>">Về trang chủ</a>
        </section>
    </div>
</t:layout>
