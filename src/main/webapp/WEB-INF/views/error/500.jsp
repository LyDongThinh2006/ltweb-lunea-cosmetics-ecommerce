<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Có lỗi xảy ra">
    <div class="container">
        <section class="error-page" aria-labelledby="error-title">
            <p class="error-code">500</p>
            <h1 id="error-title">Có lỗi xảy ra</h1>
            <p class="text-secondary">Hệ thống đang gặp sự cố tạm thời. Vui lòng thử lại sau ít phút.</p>
            <a class="btn btn-primary" href="<c:url value='/home'/>">Về trang chủ</a>
        </section>
    </div>
</t:layout>
