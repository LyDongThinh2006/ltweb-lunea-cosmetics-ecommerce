<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="productUpload" value="${fn:endsWith(requestScope['jakarta.servlet.error.request_uri'], '/admin/products/images/create')}"/>
<t:layout title="Tệp tải lên quá lớn" admin="${productUpload}" activeNav="products">
    <div class="container">
        <section class="error-page" aria-labelledby="error-title">
            <p class="error-code">413</p>
            <h1 id="error-title">Tệp tải lên quá lớn</h1>
            <c:choose>
                <c:when test="${productUpload}">
                    <p class="text-secondary">Ảnh sản phẩm được tải lên tối đa 5 MB. Hãy chọn tệp nhỏ hơn rồi thử lại.</p>
                    <a class="btn btn-primary" href="<c:url value='/admin/products'/>">Về danh sách sản phẩm</a>
                </c:when>
                <c:otherwise>
                    <p class="text-secondary">Vui lòng chọn tệp nhỏ hơn rồi thử lại.</p>
                    <a class="btn btn-primary" href="<c:url value='/home'/>">Về trang chủ</a>
                </c:otherwise>
            </c:choose>
        </section>
    </div>
</t:layout>
