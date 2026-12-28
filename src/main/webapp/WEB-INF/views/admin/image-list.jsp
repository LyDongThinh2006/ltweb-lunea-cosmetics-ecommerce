<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="productIdValue" value="${not empty product ? product.id : param.productId}"/>
<c:set var="sortOrderValue" value="${param.sortOrder != null ? param.sortOrder : '0'}"/>
<c:url var="backToProductUrl" value="/admin/products/edit">
    <c:param name="id" value="${productIdValue}"/>
</c:url>
<t:layout title="Quản lý ảnh sản phẩm" admin="true" activeNav="products"
          extraJs="/assets/js/admin-product-images.js">
    <div class="page-toolbar">
        <div>
            <p class="eyebrow">SẢN PHẨM · <c:out value="${product.name}"/></p>
            <h1>Quản lý ảnh sản phẩm &amp; biến thể</h1>
        </div>
        <div class="table-actions">
            <a class="btn btn-outline" href="${backToProductUrl}">&larr; Quay lại sản phẩm</a>
            <a class="btn btn-ghost" href="<c:url value='/admin/products'/>">Danh sách sản phẩm</a>
        </div>
    </div>

    <c:if test="${not empty errors}">
        <div class="alert alert-danger" role="alert">
            <span>Vui lòng kiểm tra lại thông tin ảnh được đánh dấu bên dưới.</span>
        </div>
    </c:if>

    <section class="form-card">
        <h2 class="h3">Thêm ảnh mới</h2>
        <form method="post" enctype="multipart/form-data" action="<c:url value='/admin/products/images/create'/>" data-submit-once novalidate>
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <input type="hidden" name="productId" value="${fn:escapeXml(productIdValue)}">

            <div class="form-grid">
                <div class="form-group span-2">
                    <label class="form-label" for="image-file">Tải ảnh lên</label>
                    <input id="image-file" name="image" type="file"
                           class="form-control ${not empty errors.image ? 'is-invalid' : ''}"
                           accept="image/jpeg,image/png,image/webp" data-max-image-bytes="${maxImageBytes}"
                           aria-invalid="${not empty errors.image}"
                           aria-describedby="image-file-hint${not empty errors.image ? ' image-file-error' : ''}">
                    <small class="form-hint" id="image-file-hint">JPEG, PNG hoặc WebP. Tối đa 5 MB.</small>
                    <small class="form-error" id="image-file-error" role="alert" ${empty errors.image ? 'hidden' : ''}><c:out value="${errors.image}"/></small>
                </div>
                <div class="form-group span-2">
                    <label class="form-label" for="image-url">
                        Hoặc dùng đường dẫn ảnh cục bộ
                    </label>
                    <input
                        id="image-url"
                        type="text"
                        name="url"
                        class="form-control ${not empty errors.url ? 'is-invalid' : ''}"
                        value="${fn:escapeXml(param.url)}"
                        maxlength="500"
                        placeholder="/assets/images/products/serum-lavender.svg"
                    >
                    <small class="form-hint">
                                        Chọn đường dẫn ảnh có sẵn dưới <code>/assets/images/</code>.
                        Ảnh mẫu sẵn có: <code>/assets/images/products/serum-lavender.svg</code>,
                        <code>/assets/images/products/cream-pearl.svg</code>,
                        <code>/assets/images/products/sunscreen-moon-blue.svg</code>,
                        <code>/assets/images/products/lip-rose-mist.svg</code>.
                    </small>
                    <c:if test="${not empty errors.url}">
                        <small class="form-error"><c:out value="${errors.url}"/></small>
                    </c:if>
                </div>

                <div class="form-group">
                    <label class="form-label" for="image-variant">Gắn với biến thể</label>
                    <select
                        id="image-variant"
                        name="variantId"
                        class="form-select ${not empty errors.variantId ? 'is-invalid' : ''}"
                    >
                        <option value="">-- Ảnh chung của sản phẩm --</option>
                        <c:forEach var="variant" items="${product.variants}">
                            <option value="${variant.id}" ${param.variantId == variant.id ? 'selected' : ''}>
                                <c:out value="${variant.sku}"/> — <c:out value="${variant.variantName}"/>
                            </option>
                        </c:forEach>
                    </select>
                    <small class="form-hint">Để trống nếu là ảnh chung hiển thị trên danh sách; chọn biến thể để tự đổi ảnh khi khách chọn phân loại.</small>
                    <c:if test="${not empty errors.variantId}">
                        <small class="form-error"><c:out value="${errors.variantId}"/></small>
                    </c:if>
                </div>

                <div class="form-group">
                    <label class="form-label" for="image-order">Thứ tự hiển thị</label>
                    <input
                        id="image-order"
                        type="number"
                        name="sortOrder"
                        class="form-control ${not empty errors.sortOrder ? 'is-invalid' : ''}"
                        value="${fn:escapeXml(sortOrderValue)}"
                        min="0"
                        step="1"
                    >
                    <small class="form-hint">Số nhỏ hiển thị trước trong thư viện ảnh.</small>
                    <c:if test="${not empty errors.sortOrder}">
                        <small class="form-error"><c:out value="${errors.sortOrder}"/></small>
                    </c:if>
                </div>

                <div class="form-group span-2">
                    <label class="checkbox-card">
                        <input
                            type="checkbox"
                            name="isPrimary"
                            value="true"
                            ${param.isPrimary == 'true' or param.isPrimary == 'on' ? 'checked' : ''}
                        >
                        <span>Đặt làm ảnh chính của nhóm (tự bỏ ảnh chính cũ trong cùng nhóm)</span>
                    </label>
                </div>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn btn-primary">+ Thêm ảnh</button>
            </div>
        </form>
    </section>

    <section class="admin-section">
        <div class="page-toolbar">
            <div>
                <p class="eyebrow">THƯ VIỆN ẢNH</p>
                <h2>Danh sách ảnh hiện có (<c:out value="${fn:length(images)}"/>)</h2>
            </div>
        </div>

        <c:choose>
            <c:when test="${empty images}">
                <div class="empty-state">
                    <h3>Chưa có ảnh nào cho sản phẩm này</h3>
                    <p class="text-secondary">Thêm ảnh chung và ảnh theo từng biến thể ở biểu mẫu phía trên.</p>
                </div>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="data-table responsive-data-table">
                        <thead>
                            <tr>
                                <th scope="col">Xem trước</th>
                                <th scope="col">Đường dẫn</th>
                                <th scope="col">Nhóm ảnh</th>
                                <th scope="col">Trạng thái</th>
                                <th scope="col">Thứ tự</th>
                                <th scope="col">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="img" items="${images}">
                                <tr>
                                    <td data-label="Xem trước">
                                        <div class="image-thumb">
                                            <img src="<c:url value='${img.url}'/>" alt="Ảnh sản phẩm #${img.id}"
                                                 width="64" height="64" data-admin-image-preview>
                                            <span class="caption" hidden>Không tải được ảnh</span>
                                        </div>
                                    </td>
                                    <td data-label="Đường dẫn"><code><c:out value="${img.url}"/></code></td>
                                    <td data-label="Nhóm ảnh">
                                        <c:choose>
                                            <c:when test="${img.general}">
                                                <span class="badge">Ảnh chung</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge badge-info">
                                                    <c:out value="${img.variantSku}"/> · <c:out value="${img.variantName}"/>
                                                </span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td data-label="Trạng thái">
                                        <c:choose>
                                            <c:when test="${img.primary}">
                                                <span class="badge badge-success">Ảnh chính</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="caption">Ảnh phụ</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td data-label="Thứ tự">
                                        <form
                                            class="inline-order-form"
                                            method="post"
                                            action="<c:url value='/admin/products/images/update-order'/>"
                                            data-submit-once
                                        >
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="id" value="${img.id}">
                                            <input type="hidden" name="productId" value="${productIdValue}">
                                            <input
                                                type="number"
                                                name="sortOrder"
                                                class="form-control order-input"
                                                value="${img.sortOrder}"
                                                min="0"
                                                step="1"
                                                aria-label="Thứ tự ảnh #${img.id}"
                                            >
                                            <button type="submit" class="btn btn-outline btn-sm">Lưu</button>
                                        </form>
                                    </td>
                                    <td data-label="Thao tác">
                                        <div class="table-actions">
                                            <c:if test="${not img.primary}">
                                                <form
                                                    method="post"
                                                    action="<c:url value='/admin/products/images/set-primary'/>"
                                                    data-submit-once
                                                >
                                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                    <input type="hidden" name="id" value="${img.id}">
                                                    <input type="hidden" name="productId" value="${productIdValue}">
                                                    <button type="submit" class="btn btn-secondary btn-sm">Đặt ảnh chính</button>
                                                </form>
                                            </c:if>
                                            <form
                                                method="post"
                                                action="<c:url value='/admin/products/images/delete'/>"
                                                data-confirm="Bạn chắc chắn muốn xóa ảnh này?"
                                                data-submit-once
                                            >
                                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                <input type="hidden" name="id" value="${img.id}">
                                                <input type="hidden" name="productId" value="${productIdValue}">
                                                <button type="submit" class="btn btn-danger btn-sm">Xóa</button>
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
    </section>
</t:layout>
