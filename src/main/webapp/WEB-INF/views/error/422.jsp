<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Dữ liệu không hợp lệ">
    <div class="container">
        <section class="error-page" aria-labelledby="error-title">
            <p class="error-code">422</p>
            <h1 id="error-title">Dữ liệu không hợp lệ</h1>
            <p class="text-secondary">Vui lòng kiểm tra lại thông tin đã nhập và thử gửi lại.</p>
            <a class="btn btn-primary" href="<c:url value='/home'/>">Về trang chủ</a>
        </section>
    </div>
</t:layout>
