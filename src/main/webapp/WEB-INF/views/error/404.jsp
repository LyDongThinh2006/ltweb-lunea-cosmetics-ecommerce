<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Không tìm thấy trang">
    <div class="container">
        <section class="error-page" aria-labelledby="error-title">
            <p class="error-code">404</p>
            <h1 id="error-title">Không tìm thấy trang</h1>
            <p class="text-secondary">Đường dẫn bạn truy cập không tồn tại hoặc nội dung đã được ẩn.</p>
            <a class="btn btn-primary" href="<c:url value='/home'/>">Về trang chủ</a>
        </section>
    </div>
</t:layout>
