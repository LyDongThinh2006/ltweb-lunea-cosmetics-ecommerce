<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="${isEdit ? 'Chỉnh sửa biến thể' : 'Thêm biến thể mới'}"/>
<c:set var="variantIdValue" value="${param.id != null ? param.id : variant.id}"/>
<c:set var="versionValue" value="${param.version != null ? param.version : variant.version}"/>
<c:set var="productIdValue" value="${not empty variant ? variant.productId : (param.productId != null ? param.productId : product.id)}"/>
<c:set var="productNameValue" value="${not empty variant ? variant.productName : product.name}"/>
<c:set var="skuValue" value="${param.sku != null ? param.sku : variant.sku}"/>
<c:set var="variantNameValue" value="${param.variantName != null ? param.variantName : variant.variantName}"/>
<c:choose>
    <c:when test="${param.price != null}">
        <c:set var="priceValue" value="${param.price}"/>
    </c:when>
    <c:when test="${not empty variant and not empty variant.price}">
        <fmt:formatNumber var="priceValue" value="${variant.price}" pattern="0" groupingUsed="false"/>
    </c:when>
    <c:otherwise>
        <c:set var="priceValue" value=""/>
    </c:otherwise>
</c:choose>
<c:set var="minThresholdValue" value="${param.minThreshold != null ? param.minThreshold : (not empty variant ? variant.minThreshold : '5')}"/>
<c:choose>
    <c:when test="${not empty errors}">
        <c:set var="activeChecked" value="${param.isActive == 'true' or param.isActive == 'on' or param.isActive == '1'}"/>
    </c:when>
    <c:when test="${not empty variant}">
        <c:set var="activeChecked" value="${variant.active}"/>
    </c:when>
    <c:otherwise>
        <c:set var="activeChecked" value="true"/>
    </c:otherwise>
</c:choose>
<c:url var="backToProductUrl" value="/admin/products/edit">
    <c:param name="id" value="${productIdValue}"/>
</c:url>
<t:layout title="${pageTitle}" admin="true" activeNav="products">
    <div class="page-toolbar">
        <div>
            <p class="eyebrow">SẢN PHẨM · <c:out value="${productNameValue}"/></p>
            <h1><c:out value="${pageTitle}"/></h1>
        </div>
        <a class="btn btn-outline" href="${backToProductUrl}">&larr; Quay lại sản phẩm</a>
    </div>

    <c:if test="${not empty errors}">
        <div class="alert alert-danger" role="alert">
            <span>Vui lòng kiểm tra lại các trường thông tin được đánh dấu bên dưới.</span>
        </div>
    </c:if>

    <section class="form-card">
        <form method="post" action="<c:url value='${formAction}'/>" data-submit-once novalidate>
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <input type="hidden" name="productId" value="${fn:escapeXml(productIdValue)}">
            <c:if test="${isEdit}">
                <input type="hidden" name="id" value="${fn:escapeXml(variantIdValue)}">
                <input type="hidden" name="version" value="${fn:escapeXml(versionValue)}">
                <input type="hidden" name="sku" value="${fn:escapeXml(skuValue)}">
            </c:if>

            <div class="form-grid">
                <div class="form-group">
                    <label class="form-label" for="variant-sku">
                        Mã SKU <span class="form-required">*</span>
                    </label>
                    <c:choose>
                        <c:when test="${isEdit}">
                            <input
                                id="variant-sku"
                                type="text"
                                class="form-control"
                                value="${fn:escapeXml(skuValue)}"
                                disabled
                            >
                            <small class="form-hint">Mã SKU không thay đổi sau khi tạo để bảo toàn dữ liệu kho và đơn hàng.</small>
                        </c:when>
                        <c:otherwise>
                            <input
                                id="variant-sku"
                                type="text"
                                name="sku"
                                class="form-control ${not empty errors.sku ? 'is-invalid' : ''}"
                                value="${fn:escapeXml(skuValue)}"
                                required
                                minlength="3"
                                maxlength="50"
                                placeholder="Ví dụ: SR-B5-30ML"
                            >
                            <small class="form-hint">3–50 ký tự gồm chữ in hoa, số và dấu gạch ngang (-).</small>
                        </c:otherwise>
                    </c:choose>
                    <c:if test="${not empty errors.sku}">
                        <small class="form-error"><c:out value="${errors.sku}"/></small>
                    </c:if>
                </div>

                <div class="form-group">
                    <label class="form-label" for="variant-name">
                        Tên biến thể <span class="form-required">*</span>
                    </label>
                    <input
                        id="variant-name"
                        type="text"
                        name="variantName"
                        class="form-control ${not empty errors.variantName ? 'is-invalid' : ''}"
                        value="${fn:escapeXml(variantNameValue)}"
                        required
                        maxlength="150"
                        placeholder="Ví dụ: Chai 30ml / Màu 01 Đỏ đất"
                    >
                    <c:if test="${not empty errors.variantName}">
                        <small class="form-error"><c:out value="${errors.variantName}"/></small>
                    </c:if>
                </div>

                <div class="form-group">
                    <label class="form-label" for="variant-price">
                        Giá bán (VNĐ) <span class="form-required">*</span>
                    </label>
                    <input
                        id="variant-price"
                        type="number"
                        name="price"
                        class="form-control ${not empty errors.price ? 'is-invalid' : ''}"
                        value="${fn:escapeXml(priceValue)}"
                        required
                        min="0"
                        step="1"
                        placeholder="350000"
                    >
                    <small class="form-hint">Nhập số nguyên đồng VNĐ (không nhập dấu phẩy hay phần thập phân).</small>
                    <c:if test="${not empty errors.price}">
                        <small class="form-error"><c:out value="${errors.price}"/></small>
                    </c:if>
                </div>

                <c:choose>
                    <c:when test="${isEdit}">
                        <div class="form-group">
                            <span class="form-label">Tồn kho hiện tại</span>
                            <div class="info-box">
                                <strong><c:out value="${variant.stockQuantity}"/></strong> sản phẩm
                                · Ngưỡng cảnh báo: <strong><c:out value="${variant.minThreshold}"/></strong>
                            </div>
                            <small class="form-hint">Số lượng tồn kho và ngưỡng cảnh báo được điều chỉnh tại phân hệ Kho.</small>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="form-group">
                            <label class="form-label" for="variant-threshold">
                                Ngưỡng cảnh báo tồn kho <span class="form-required">*</span>
                            </label>
                            <input
                                id="variant-threshold"
                                type="number"
                                name="minThreshold"
                                class="form-control ${not empty errors.minThreshold ? 'is-invalid' : ''}"
                                value="${fn:escapeXml(minThresholdValue)}"
                                required
                                min="0"
                                step="1"
                            >
                            <small class="form-hint">Tự tạo bản ghi tồn kho khởi tạo 0 cùng biến thể mới.</small>
                            <c:if test="${not empty errors.minThreshold}">
                                <small class="form-error"><c:out value="${errors.minThreshold}"/></small>
                            </c:if>
                        </div>
                    </c:otherwise>
                </c:choose>

                <div class="form-group span-2">
                    <label class="checkbox-card">
                        <input
                            type="checkbox"
                            name="isActive"
                            value="true"
                            ${activeChecked ? 'checked' : ''}
                        >
                        <span>Đang mở bán biến thể này (isActive)</span>
                    </label>
                </div>

                <div class="form-group span-2">
                    <span class="form-label">Thuộc tính biến thể (tối đa 1 giá trị cho mỗi thuộc tính)</span>
                    <c:choose>
                        <c:when test="${empty attributes}">
                            <span class="caption">Chưa có thuộc tính nào. Bạn có thể thêm tại mục Thuộc tính.</span>
                        </c:when>
                        <c:otherwise>
                            <div class="form-grid">
                                <c:forEach var="attr" items="${attributes}">
                                    <div class="form-group">
                                        <label class="form-label" for="attr-${attr.id}">
                                            <c:out value="${attr.name}"/>
                                        </label>
                                        <select
                                            id="attr-${attr.id}"
                                            name="attributeValueIds"
                                            class="form-select ${not empty errors.attributeValueIds ? 'is-invalid' : ''}"
                                        >
                                            <option value="">-- Không chọn --</option>
                                            <c:forEach var="val" items="${attr.values}">
                                                <c:set var="isValSelected" value="false"/>
                                                <c:choose>
                                                    <c:when test="${not empty errors}">
                                                        <c:forEach var="chosenId" items="${paramValues.attributeValueIds}">
                                                            <c:if test="${chosenId == val.id}">
                                                                <c:set var="isValSelected" value="true"/>
                                                            </c:if>
                                                        </c:forEach>
                                                    </c:when>
                                                    <c:when test="${not empty variant and variant.attributeValueIds.contains(val.id)}">
                                                        <c:set var="isValSelected" value="true"/>
                                                    </c:when>
                                                </c:choose>
                                                <option value="${val.id}" ${isValSelected ? 'selected' : ''}>
                                                    <c:out value="${val.value}"/>
                                                </option>
                                            </c:forEach>
                                        </select>
                                    </div>
                                </c:forEach>
                            </div>
                        </c:otherwise>
                    </c:choose>
                    <c:if test="${not empty errors.attributeValueIds}">
                        <small class="form-error"><c:out value="${errors.attributeValueIds}"/></small>
                    </c:if>
                </div>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn btn-primary">
                    <c:out value="${isEdit ? 'Lưu biến thể' : 'Tạo biến thể'}"/>
                </button>
                <a class="btn btn-outline" href="${backToProductUrl}">Hủy</a>
            </div>
        </form>
    </section>
</t:layout>
