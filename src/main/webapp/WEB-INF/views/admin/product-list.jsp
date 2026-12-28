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

    <form class="form-card" method="get" action="<c:url value='/admin/products'/>">
        <div class="form-grid">
            <div class="form-group">
                <label class="form-label" for="admin-product-search">Tên, slug hoặc SKU</label>
                <input class="form-control" id="admin-product-search" type="search" name="keyword"
                       maxlength="120" value="${fn:escapeXml(param.keyword)}">
            </div>
            <div class="form-group">
                <label class="form-label" for="admin-product-brand">Thương hiệu</label>
                <select class="form-select" id="admin-product-brand" name="brandId">
                    <option value="">Tất cả</option>
                    <c:forEach var="brand" items="${brands}">
                        <option value="${brand.id}" ${param.brandId eq brand.id.toString() ? 'selected' : ''}>
                            <c:out value="${brand.name}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="form-group">
                <label class="form-label" for="admin-product-category">Danh mục</label>
                <select class="form-select" id="admin-product-category" name="categoryId">
                    <option value="">Tất cả</option>
                    <c:forEach var="category" items="${categories}">
                        <option value="${category.id}" ${param.categoryId eq category.id.toString() ? 'selected' : ''}>
                            <c:out value="${category.name}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="form-group">
                <label class="form-label" for="admin-product-status">Trạng thái</label>
                <select class="form-select" id="admin-product-status" name="status">
                    <option value="">Tất cả</option>
                    <option value="ACTIVE" ${param.status eq 'ACTIVE' ? 'selected' : ''}>Đang bán</option>
                    <option value="HIDDEN" ${param.status eq 'HIDDEN' ? 'selected' : ''}>Đang ẩn</option>
                </select>
                <c:if test="${not empty errors.status}"><p class="form-error" role="alert"><c:out value="${errors.status}"/></p></c:if>
            </div>
        </div>
        <div class="form-actions">
            <button class="btn btn-primary" type="submit">Lọc sản phẩm</button>
            <a class="btn btn-outline" href="<c:url value='/admin/products'/>">Xóa lọc</a>
        </div>
    </form>

    <c:choose>
        <c:when test="${not empty errors}"/>
        <c:when test="${empty products and (filter.hasActiveFilters or not empty param.status)}">
            <p class="empty-state">Không tìm thấy sản phẩm phù hợp.</p>
        </c:when>
        <c:when test="${empty products}">
            <section class="empty-state">
                <h3>Chưa có sản phẩm nào</h3>
                <p class="text-secondary">Tạo sản phẩm đầu tiên rồi thêm các biến thể kèm tồn kho cho cửa hàng LUNEA.</p>
                <a class="btn btn-primary" href="<c:url value='/admin/products/new'/>">Thêm sản phẩm</a>
            </section>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table class="data-table responsive-data-table">
                    <thead>
                        <tr>
                            <th scope="col">ID</th>
                            <th scope="col">Sản phẩm</th>
                            <th scope="col">Thương hiệu</th>
                            <th scope="col">Danh mục</th>
                            <th scope="col">Biến thể</th>
                            <th scope="col">Trạng thái</th>
                            <th scope="col">Thao tác</th>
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
                                <td data-label="ID">#<c:out value="${product.id}"/></td>
                                <td data-label="Sản phẩm">
                                    <strong><c:out value="${product.name}"/></strong>
                                    <div class="caption">/<c:out value="${product.slug}"/></div>
                                </td>
                                <td data-label="Thương hiệu"><c:out value="${product.brandName}"/></td>
                                <td data-label="Danh mục"><c:out value="${product.categoryName}"/></td>
                                <td data-label="Biến thể">
                                    <span class="badge"><c:out value="${product.variantCount}"/> biến thể</span>
                                </td>
                                <td data-label="Trạng thái">
                                    <c:choose>
                                        <c:when test="${product.active}">
                                            <span class="badge badge-success">Đang bán</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge badge-warning">Đang ẩn</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td data-label="Thao tác">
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
