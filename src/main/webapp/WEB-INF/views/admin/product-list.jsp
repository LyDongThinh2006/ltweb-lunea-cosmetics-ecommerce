<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Quản lý sản phẩm" admin="true" activeNav="products">
    <div class="page-toolbar">
        <div>
            <p class="eyebrow">HÀNG HÓA</p>
            <h1>Quản lý sản phẩm</h1>
        </div>
        <a class="btn btn-primary" href="<c:url value='/admin/products/new'/>">+ Thêm sản phẩm</a>
    </div>

    <c:choose>
        <c:when test="${empty products}">
            <section class="empty-state">
                <h3>Chưa có sản phẩm nào</h3>
                <p class="text-secondary">Tạo sản phẩm đầu tiên rồi thêm các biến thể kèm tồn kho cho cửa hàng LUNEA.</p>
                <a class="btn btn-primary" href="<c:url value='/admin/products/new'/>">Thêm sản phẩm</a>
            </section>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Sản phẩm</th>
                            <th>Thương hiệu</th>
                            <th>Danh mục</th>
                            <th>Biến thể</th>
                            <th>Trạng thái</th>
                            <th>Thao tác</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="product" items="${products}">
                            <c:url var="editUrl" value="/admin/products/edit">
                                <c:param name="id" value="${product.id}"/>
                            </c:url>
                            <c:url var="imagesUrl" value="/admin/products/images">
                                <c:param name="productId" value="${product.id}"/>
                            </c:url>
                            <tr>
                                <td>#<c:out value="${product.id}"/></td>
                                <td>
                                    <strong><c:out value="${product.name}"/></strong>
                                    <div class="caption">/<c:out value="${product.slug}"/></div>
                                </td>
                                <td><c:out value="${product.brandName}"/></td>
                                <td><c:out value="${product.categoryName}"/></td>
                                <td>
                                    <span class="badge"><c:out value="${product.variantCount}"/> biến thể</span>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${product.active}">
                                            <span class="badge badge-success">Đang bán</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge badge-warning">Đang ẩn</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <div class="table-actions">
                                        <a class="btn btn-outline btn-sm" href="${editUrl}">Sửa &amp; Biến thể</a>
                                        <a class="btn btn-ghost btn-sm" href="${imagesUrl}">Ảnh</a>
                                        <form
                                            method="post"
                                            action="<c:url value='/admin/products/toggle-status'/>"
                                            data-confirm="Bạn chắc chắn muốn ${product.active ? 'ẩn' : 'hiện'} sản phẩm ${fn:escapeXml(product.name)}?"
                                            data-submit-once
                                        >
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="id" value="${product.id}">
                                            <input type="hidden" name="status" value="${product.active ? 'HIDDEN' : 'ACTIVE'}">
                                            <button
                                                type="submit"
                                                class="btn ${product.active ? 'btn-danger' : 'btn-secondary'} btn-sm"
                                            >
                                                <c:out value="${product.active ? 'Ẩn' : 'Hiện'}"/>
                                            </button>
                                        </form>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</t:layout>
