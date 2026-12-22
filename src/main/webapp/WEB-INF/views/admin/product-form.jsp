<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="${isEdit ? 'Chỉnh sửa sản phẩm' : 'Thêm sản phẩm'}"/>
<c:set var="productIdValue" value="${param.id != null ? param.id : product.id}"/>
<c:set var="versionValue" value="${param.version != null ? param.version : product.version}"/>
<c:set var="nameValue" value="${param.name != null ? param.name : product.name}"/>
<c:set var="slugValue" value="${param.slug != null ? param.slug : product.slug}"/>
<c:set var="brandIdValue" value="${param.brandId != null ? param.brandId : product.brandId}"/>
<c:set var="categoryIdValue" value="${param.categoryId != null ? param.categoryId : product.categoryId}"/>
<c:set var="statusValue" value="${param.status != null ? param.status : (not empty product ? product.status.name() : 'ACTIVE')}"/>
<c:set var="descriptionValue" value="${param.description != null ? param.description : product.description}"/>
<c:set var="ingredientsValue" value="${param.ingredients != null ? param.ingredients : product.ingredients}"/>
<c:set var="usageGuideValue" value="${param.usageGuide != null ? param.usageGuide : product.usageGuide}"/>
<t:layout title="${pageTitle}" admin="true" activeNav="products">
    <div class="page-toolbar">
        <div>
            <p class="eyebrow">HÀNG HÓA · SẢN PHẨM</p>
            <h1><c:out value="${pageTitle}"/></h1>
        </div>
        <a class="btn btn-outline" href="<c:url value='/admin/products'/>">&larr; Quay lại danh sách</a>
    </div>

    <c:if test="${not empty errors}">
        <div class="alert alert-danger" role="alert">
            <span>Vui lòng kiểm tra lại các trường thông tin được đánh dấu bên dưới.</span>
        </div>
    </c:if>

    <section class="form-card">
        <form method="post" action="<c:url value='${formAction}'/>" data-submit-once novalidate>
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <c:if test="${isEdit}">
                <input type="hidden" name="id" value="${fn:escapeXml(productIdValue)}">
                <input type="hidden" name="version" value="${fn:escapeXml(versionValue)}">
            </c:if>

            <div class="form-grid">
                <div class="form-group">
                    <label class="form-label" for="product-name">
                        Tên sản phẩm <span class="form-required">*</span>
                    </label>
                    <input
                        id="product-name"
                        type="text"
                        name="name"
                        class="form-control ${not empty errors.name ? 'is-invalid' : ''}"
                        value="${fn:escapeXml(nameValue)}"
                        required
                        minlength="2"
                        maxlength="200"
                        placeholder="Ví dụ: Tinh chất phục hồi Lavender B5"
                    >
                    <c:if test="${not empty errors.name}">
                        <small class="form-error"><c:out value="${errors.name}"/></small>
                    </c:if>
                </div>

                <div class="form-group">
                    <label class="form-label" for="product-slug">
                        Slug URL <span class="form-required">*</span>
                    </label>
                    <input
                        id="product-slug"
                        type="text"
                        name="slug"
                        class="form-control ${not empty errors.slug ? 'is-invalid' : ''}"
                        value="${fn:escapeXml(slugValue)}"
                        required
                        maxlength="220"
                        placeholder="tinh-chat-phuc-hoi-lavender-b5"
                    >
                    <small class="form-hint">Chỉ dùng chữ thường không dấu, số và dấu gạch ngang (-).</small>
                    <c:if test="${not empty errors.slug}">
                        <small class="form-error"><c:out value="${errors.slug}"/></small>
                    </c:if>
                </div>

                <div class="form-group">
                    <label class="form-label" for="product-brand">
                        Thương hiệu <span class="form-required">*</span>
                    </label>
                    <select
                        id="product-brand"
                        name="brandId"
                        class="form-select ${not empty errors.brandId ? 'is-invalid' : ''}"
                        required
                    >
                        <option value="">-- Chọn thương hiệu --</option>
                        <c:forEach var="brand" items="${brands}">
                            <option value="${brand.id}" ${brandIdValue == brand.id ? 'selected' : ''}>
                                <c:out value="${brand.name}"/>
                            </option>
                        </c:forEach>
                    </select>
                    <c:if test="${not empty errors.brandId}">
                        <small class="form-error"><c:out value="${errors.brandId}"/></small>
                    </c:if>
                </div>

                <div class="form-group">
                    <label class="form-label" for="product-category">
                        Danh mục <span class="form-required">*</span>
                    </label>
                    <select
                        id="product-category"
                        name="categoryId"
                        class="form-select ${not empty errors.categoryId ? 'is-invalid' : ''}"
                        required
                    >
                        <option value="">-- Chọn danh mục --</option>
                        <c:forEach var="category" items="${categories}">
                            <option value="${category.id}" ${categoryIdValue == category.id ? 'selected' : ''}>
                                <c:out value="${category.displayName}"/>
                            </option>
                        </c:forEach>
                    </select>
                    <c:if test="${not empty errors.categoryId}">
                        <small class="form-error"><c:out value="${errors.categoryId}"/></small>
                    </c:if>
                </div>

                <div class="form-group">
                    <label class="form-label" for="product-status">
                        Trạng thái hiển thị <span class="form-required">*</span>
                    </label>
                    <select
                        id="product-status"
                        name="status"
                        class="form-select ${not empty errors.status ? 'is-invalid' : ''}"
                        required
                    >
                        <option value="ACTIVE" ${statusValue == 'ACTIVE' ? 'selected' : ''}>Đang bán (ACTIVE)</option>
                        <option value="HIDDEN" ${statusValue == 'HIDDEN' ? 'selected' : ''}>Đang ẩn (HIDDEN)</option>
                    </select>
                    <c:if test="${not empty errors.status}">
                        <small class="form-error"><c:out value="${errors.status}"/></small>
                    </c:if>
                </div>

                <div class="form-group span-2">
                    <span class="form-label">Phù hợp với loại da</span>
                    <c:choose>
                        <c:when test="${empty skinTypes}">
                            <span class="caption">Chưa có loại da nào. Bạn có thể thêm tại mục Loại da.</span>
                        </c:when>
                        <c:otherwise>
                            <div class="checkbox-grid">
                                <c:forEach var="skinType" items="${skinTypes}">
                                    <c:set var="isSkinChecked" value="false"/>
                                    <c:choose>
                                        <c:when test="${not empty errors}">
                                            <c:forEach var="selectedId" items="${paramValues.skinTypeIds}">
                                                <c:if test="${selectedId == skinType.id}">
                                                    <c:set var="isSkinChecked" value="true"/>
                                                </c:if>
                                            </c:forEach>
                                        </c:when>
                                        <c:when test="${not empty product and product.skinTypeIds.contains(skinType.id)}">
                                            <c:set var="isSkinChecked" value="true"/>
                                        </c:when>
                                    </c:choose>
                                    <label class="checkbox-card">
                                        <input
                                            type="checkbox"
                                            name="skinTypeIds"
                                            value="${skinType.id}"
                                            ${isSkinChecked ? 'checked' : ''}
                                        >
                                        <span><c:out value="${skinType.name}"/></span>
                                    </label>
                                </c:forEach>
                            </div>
                        </c:otherwise>
                    </c:choose>
                    <c:if test="${not empty errors.skinTypeIds}">
                        <small class="form-error"><c:out value="${errors.skinTypeIds}"/></small>
                    </c:if>
                </div>

                <div class="form-group span-2">
                    <label class="form-label" for="product-description">Mô tả sản phẩm</label>
                    <textarea
                        id="product-description"
                        name="description"
                        class="form-textarea ${not empty errors.description ? 'is-invalid' : ''}"
                        maxlength="5000"
                        placeholder="Công dụng nổi bật, kết cấu, cảm giác trên da..."
                    ><c:out value="${descriptionValue}"/></textarea>
                    <c:if test="${not empty errors.description}">
                        <small class="form-error"><c:out value="${errors.description}"/></small>
                    </c:if>
                </div>

                <div class="form-group">
                    <label class="form-label" for="product-ingredients">Thành phần</label>
                    <textarea
                        id="product-ingredients"
                        name="ingredients"
                        class="form-textarea ${not empty errors.ingredients ? 'is-invalid' : ''}"
                        maxlength="5000"
                        placeholder="Aqua, Panthenol (B5), Niacinamide..."
                    ><c:out value="${ingredientsValue}"/></textarea>
                    <c:if test="${not empty errors.ingredients}">
                        <small class="form-error"><c:out value="${errors.ingredients}"/></small>
                    </c:if>
                </div>

                <div class="form-group">
                    <label class="form-label" for="product-usage">Hướng dẫn sử dụng</label>
                    <textarea
                        id="product-usage"
                        name="usageGuide"
                        class="form-textarea ${not empty errors.usageGuide ? 'is-invalid' : ''}"
                        maxlength="5000"
                        placeholder="Dùng 2–3 giọt sau bước toner, sáng và tối..."
                    ><c:out value="${usageGuideValue}"/></textarea>
                    <c:if test="${not empty errors.usageGuide}">
                        <small class="form-error"><c:out value="${errors.usageGuide}"/></small>
                    </c:if>
                </div>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn btn-primary">
                    <c:out value="${isEdit ? 'Lưu thay đổi' : 'Tạo sản phẩm'}"/>
                </button>
                <a class="btn btn-outline" href="<c:url value='/admin/products'/>">Hủy</a>
            </div>
        </form>
    </section>

    <c:if test="${isEdit and not empty product}">
        <c:url var="newVariantUrl" value="/admin/products/variants/new">
            <c:param name="productId" value="${product.id}"/>
        </c:url>
        <c:url var="imagesUrl" value="/admin/products/images">
            <c:param name="productId" value="${product.id}"/>
        </c:url>
        <section class="admin-section">
            <div class="page-toolbar">
                <div>
                    <p class="eyebrow">BIẾN THỂ &amp; TỒN KHO</p>
                    <h2>Danh sách biến thể</h2>
                </div>
                <div class="table-actions">
                    <a class="btn btn-outline btn-sm" href="${imagesUrl}">Quản lý ảnh</a>
                    <a class="btn btn-primary btn-sm" href="${newVariantUrl}">+ Thêm biến thể</a>
                </div>
            </div>

            <c:choose>
                <c:when test="${empty product.variants}">
                    <div class="empty-state">
                        <h3>Chưa có biến thể nào</h3>
                        <p class="text-secondary">Sản phẩm cần ít nhất một biến thể (SKU, giá bán, tồn kho) để bán trên cửa hàng.</p>
                        <a class="btn btn-primary btn-sm" href="${newVariantUrl}">Thêm biến thể đầu tiên</a>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="table-wrap">
                        <table class="data-table responsive-data-table">
                            <thead>
                                <tr>
                                    <th scope="col">SKU</th>
                                    <th scope="col">Tên biến thể</th>
                                    <th scope="col">Thuộc tính</th>
                                    <th scope="col">Giá bán</th>
                                    <th scope="col">Tồn kho</th>
                                    <th scope="col">Trạng thái</th>
                                    <th scope="col">Thao tác</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="variant" items="${product.variants}">
                                    <c:url var="editVariantUrl" value="/admin/products/variants/edit">
                                        <c:param name="id" value="${variant.id}"/>
                                    </c:url>
                                    <tr>
                                        <td data-label="SKU"><code><c:out value="${variant.sku}"/></code></td>
                                        <td data-label="Tên biến thể"><strong><c:out value="${variant.variantName}"/></strong></td>
                                        <td data-label="Thuộc tính">
                                            <c:choose>
                                                <c:when test="${empty variant.attributeLabels}">
                                                    <span class="caption">—</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <div class="chip-list">
                                                        <c:forEach var="label" items="${variant.attributeLabels}">
                                                            <span class="badge"><c:out value="${label}"/></span>
                                                        </c:forEach>
                                                    </div>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td data-label="Giá bán" class="price-text">
                                            <fmt:formatNumber value="${variant.price}" pattern="#,##0"/> đ
                                        </td>
                                        <td data-label="Tồn kho">
                                            <span><c:out value="${variant.stockQuantity}"/></span>
                                            <span class="caption">(ngưỡng <c:out value="${variant.minThreshold}"/>)</span>
                                            <c:if test="${variant.lowStock}">
                                                <span class="badge badge-warning">Dưới ngưỡng</span>
                                            </c:if>
                                        </td>
                                        <td data-label="Trạng thái">
                                            <c:choose>
                                                <c:when test="${variant.active}">
                                                    <span class="badge badge-success">Đang bán</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge badge-danger">Ngừng bán</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td data-label="Thao tác">
                                            <a class="btn btn-outline btn-sm" href="${editVariantUrl}">Sửa</a>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>
    </c:if>
</t:layout>
