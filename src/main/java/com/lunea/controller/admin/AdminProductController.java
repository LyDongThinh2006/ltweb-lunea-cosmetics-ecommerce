package com.lunea.controller.admin;

import com.lunea.controller.BaseController;
import com.lunea.dto.ProductFilterDTO;
import com.lunea.dto.ProductFormDTO;
import com.lunea.dto.ProductImageFormDTO;
import com.lunea.dto.VariantFormDTO;
import com.lunea.entity.enums.EProductStatus;
import com.lunea.exception.BusinessException;
import com.lunea.exception.NotFoundException;
import com.lunea.exception.ValidationException;
import com.lunea.service.ProductAdminService;
import com.lunea.util.FlashUtil;
import com.lunea.util.ParamsUtil;
import com.lunea.util.ProductImageStorage;
import com.lunea.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

@WebServlet({ "/admin/products", "/admin/products/*" })
@MultipartConfig(maxFileSize = ProductImageStorage.MAX_IMAGE_BYTES, maxRequestSize = ProductImageStorage.MAX_REQUEST_BYTES)
public final class AdminProductController extends BaseController {
    private final ProductAdminService productAdminService = new ProductAdminService();
    private final ProductImageStorage imageStorage = new ProductImageStorage();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        switch (action(request)) {
            case "", "/" -> showProductList(request, response);
            case "/new" -> showNewProductForm(request, response);
            case "/edit" -> showEditProductForm(request, response);
            case "/variants/new" -> showNewVariantForm(request, response);
            case "/variants/edit" -> showEditVariantForm(request, response);
            case "/images" -> showImageList(request, response);
            default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        switch (action(request)) {
            case "/create" -> createProduct(request, response);
            case "/update" -> updateProduct(request, response);
            case "/toggle-status" -> toggleProductStatus(request, response);
            case "/variants/create" -> createVariant(request, response);
            case "/variants/update" -> updateVariant(request, response);
            case "/images/create" -> createImage(request, response);
            case "/images/set-primary" -> setPrimaryImage(request, response);
            case "/images/update-order" -> updateImageOrder(request, response);
            case "/images/delete" -> deleteImage(request, response);
            default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void showForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String currentAction = action(request);
        if (currentAction.isEmpty() || "/".equals(currentAction)) {
            renderProductList(request, response);
            return;
        }
        if (currentAction.startsWith("/images/")) {
            Long productId = tryParseLong(request, "productId");
            if (productId != null) {
                try {
                    request.setAttribute("product", productAdminService.getProductForEdit(productId));
                    request.setAttribute("images", productAdminService.findImagesByProduct(productId));
                } catch (NotFoundException ignored) {
                    // Đã có lỗi validation khác; vẫn hiển thị lại form.
                }
            }
            renderImageList(request, response);
            return;
        }
        if (currentAction.startsWith("/variants/")) {
            boolean isEdit = "/variants/update".equals(currentAction);
            loadVariantFormReferenceData(request, isEdit);
            request.setAttribute("isEdit", isEdit);
            request.setAttribute(
                    "formAction",
                    isEdit ? "/admin/products/variants/update" : "/admin/products/variants/create");
            render(request, response, "admin/variant-form");
            return;
        }

        boolean isEdit = "/update".equals(currentAction);
        loadProductFormOptions(request);
        if (isEdit) {
            Long id = tryParseLong(request, "id");
            if (id != null) {
                try {
                    request.setAttribute("product", productAdminService.getProductForEdit(id));
                } catch (NotFoundException ignored) {
                    // Đã có lỗi validation khác; vẫn hiển thị lại form với dữ liệu người dùng nhập.
                }
            }
        }
        request.setAttribute("isEdit", isEdit);
        request.setAttribute("formAction", isEdit ? "/admin/products/update" : "/admin/products/create");
        render(request, response, "admin/product-form");
    }

    @Override
    protected String fallbackPath(HttpServletRequest request) {
        String currentAction = action(request);
        if (currentAction.startsWith("/images/")) {
            Long productId = tryParseLong(request, "productId");
            if (productId != null) {
                return "/admin/products/images?productId=" + productId;
            }
        } else if (currentAction.startsWith("/variants/")) {
            Long productId = tryParseLong(request, "productId");
            if (productId != null) {
                return "/admin/products/edit?id=" + productId;
            }
        } else if ("/update".equals(currentAction)) {
            Long id = tryParseLong(request, "id");
            if (id != null) {
                return "/admin/products/edit?id=" + id;
            }
        }
        return "/admin/products";
    }

    private void showProductList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ProductFilterDTO filter = ProductFilterDTO.from(request);
        EProductStatus status = ParamsUtil.enumOrNull(request, "status", EProductStatus.class);
        request.setAttribute("filter", filter);
        request.setAttribute("products", productAdminService.searchProducts(filter, status));
        renderProductList(request, response);
    }

    private void renderProductList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("brands", productAdminService.findAllBrands());
        request.setAttribute("categories", productAdminService.findAllCategories());
        render(request, response, "admin/product-list");
    }

    private void showNewProductForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        loadProductFormOptions(request);
        request.setAttribute("isEdit", false);
        request.setAttribute("formAction", "/admin/products/create");
        render(request, response, "admin/product-form");
    }

    private void showEditProductForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long id = parseRequiredId(request, "id", "Mã sản phẩm không hợp lệ");
        request.setAttribute("product", productAdminService.getProductForEdit(id));
        loadProductFormOptions(request);
        request.setAttribute("isEdit", true);
        request.setAttribute("formAction", "/admin/products/update");
        render(request, response, "admin/product-form");
    }

    private void showNewVariantForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long productId = parseRequiredId(request, "productId", "Mã sản phẩm không hợp lệ");
        request.setAttribute("product", productAdminService.getProductSummary(productId));
        request.setAttribute("attributes", productAdminService.findAllAttributes());
        request.setAttribute("isEdit", false);
        request.setAttribute("formAction", "/admin/products/variants/create");
        render(request, response, "admin/variant-form");
    }

    private void showEditVariantForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long id = parseRequiredId(request, "id", "Mã biến thể không hợp lệ");
        request.setAttribute("variant", productAdminService.getVariantForEdit(id));
        request.setAttribute("attributes", productAdminService.findAllAttributes());
        request.setAttribute("isEdit", true);
        request.setAttribute("formAction", "/admin/products/variants/update");
        render(request, response, "admin/variant-form");
    }

    private void createProduct(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        ProductFormDTO form = ProductFormDTO.from(request);
        ValidationUtil.check(form);
        Long id = productAdminService.createProduct(form);
        FlashUtil.success(request, "Thêm sản phẩm thành công. Bạn có thể thêm biến thể bên dưới.");
        response.sendRedirect(request.getContextPath() + "/admin/products/edit?id=" + id);
    }

    private void updateProduct(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        ProductFormDTO form = ProductFormDTO.from(request);
        if (form.id() == null) {
            throw new BusinessException("Thiếu mã sản phẩm cần cập nhật");
        }
        ValidationUtil.check(form);
        productAdminService.updateProduct(form.id(), form);
        FlashUtil.success(request, "Cập nhật sản phẩm thành công");
        response.sendRedirect(request.getContextPath() + "/admin/products/edit?id=" + form.id());
    }

    private void toggleProductStatus(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        Long id = parseRequiredId(request, "id", "Mã sản phẩm không hợp lệ");
        EProductStatus nextStatus = parseStatus(ParamsUtil.trimmed(request, "status"));
        productAdminService.changeProductStatus(id, nextStatus);
        String msg = nextStatus == EProductStatus.ACTIVE
            ? "Đã hiện sản phẩm trên cửa hàng"
            : "Đã ẩn sản phẩm khỏi cửa hàng";
        FlashUtil.success(request, msg);
        response.sendRedirect(request.getContextPath() + "/admin/products");
    }

    private void createVariant(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        VariantFormDTO form = VariantFormDTO.from(request);
        ValidationUtil.check(form);
        productAdminService.createVariant(form);
        FlashUtil.success(request, "Thêm biến thể và khởi tạo tồn kho thành công");
        response.sendRedirect(request.getContextPath() + "/admin/products/edit?id=" + form.productId());
    }

    private void updateVariant(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        VariantFormDTO form = VariantFormDTO.from(request);
        if (form.id() == null) {
            throw new BusinessException("Thiếu mã biến thể cần cập nhật");
        }
        ValidationUtil.check(form);
        productAdminService.updateVariant(form.id(), form);
        FlashUtil.success(request, "Cập nhật biến thể thành công");
        response.sendRedirect(request.getContextPath() + "/admin/products/edit?id=" + form.productId());
    }

    private void showImageList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long productId = parseRequiredId(request, "productId", "Mã sản phẩm không hợp lệ");
        request.setAttribute("product", productAdminService.getProductForEdit(productId));
        request.setAttribute("images", productAdminService.findImagesByProduct(productId));
        renderImageList(request, response);
    }

    private void renderImageList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("maxImageBytes", ProductImageStorage.MAX_IMAGE_BYTES);
        render(request, response, "admin/image-list");
    }

    private void createImage(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String contentType = request.getContentType();
        Part image;
        try {
            image = contentType != null && contentType.toLowerCase(Locale.ROOT).startsWith("multipart/form-data")
                    ? request.getPart("image") : null;
        } catch (IllegalStateException failure) {
            response.sendError(HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE);
            return;
        }
        String url = ParamsUtil.trimmed(request, "url");
        Path storedFile = null;
        if (image != null && image.getSubmittedFileName() != null && !image.getSubmittedFileName().isBlank()) {
            if (!url.isEmpty()) {
                throw new ValidationException(Map.of("image", "Chỉ chọn một tệp ảnh hoặc một đường dẫn"));
            }
            storedFile = imageStorage.save(image);
            url = "/media/" + storedFile.getFileName();
        }
        ProductImageFormDTO form;
        try {
            form = ProductImageFormDTO.from(request, url);
            ValidationUtil.check(form);
            productAdminService.addProductImage(form);
        } catch (RuntimeException failure) {
            if (storedFile != null) {
                ProductImageStorage.deleteFailedUpload(storedFile, failure);
            }
            throw failure;
        }
        FlashUtil.success(request, "Thêm ảnh sản phẩm thành công");
        response.sendRedirect(request.getContextPath() + "/admin/products/images?productId=" + form.getProductId());
    }

    private void setPrimaryImage(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        Long imageId = parseRequiredId(request, "id", "Mã ảnh không hợp lệ");
        Long productId = productAdminService.setPrimaryImage(imageId);
        FlashUtil.success(request, "Đã đặt làm ảnh chính");
        response.sendRedirect(request.getContextPath() + "/admin/products/images?productId=" + productId);
    }

    private void updateImageOrder(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        Long imageId = parseRequiredId(request, "id", "Mã ảnh không hợp lệ");
        int sortOrder = parseRequiredInt(request, "sortOrder", "Thứ tự hiển thị phải là số nguyên không âm");
        Long productId = productAdminService.updateImageSortOrder(imageId, sortOrder);
        FlashUtil.success(request, "Đã cập nhật thứ tự ảnh");
        response.sendRedirect(request.getContextPath() + "/admin/products/images?productId=" + productId);
    }

    private void deleteImage(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        Long imageId = parseRequiredId(request, "id", "Mã ảnh không hợp lệ");
        Long productId = productAdminService.deleteProductImage(imageId);
        FlashUtil.success(request, "Đã xóa ảnh sản phẩm");
        response.sendRedirect(request.getContextPath() + "/admin/products/images?productId=" + productId);
    }

    private void loadProductFormOptions(HttpServletRequest request) {
        request.setAttribute("brands", productAdminService.findAllBrands());
        request.setAttribute("categories", productAdminService.findAllCategories());
        request.setAttribute("skinTypes", productAdminService.findAllSkinTypes());
    }

    private void loadVariantFormReferenceData(HttpServletRequest request, boolean isEdit) {
        request.setAttribute("attributes", productAdminService.findAllAttributes());
        if (isEdit) {
            Long id = tryParseLong(request, "id");
            if (id != null) {
                try {
                    request.setAttribute("variant", productAdminService.getVariantForEdit(id));
                    return;
                } catch (NotFoundException ignored) {
                    // Bỏ qua nếu ID không tồn tại.
                }
            }
        }
        Long productId = tryParseLong(request, "productId");
        if (productId != null) {
            try {
                request.setAttribute("product", productAdminService.getProductSummary(productId));
            } catch (NotFoundException ignored) {
                // Bỏ qua nếu productId không tồn tại.
            }
        }
    }

    private static Long parseRequiredId(HttpServletRequest request, String paramName, String message) {
        try {
            return ParamsUtil.requiredLong(request, paramName);
        } catch (ValidationException failure) {
            throw new BusinessException(message);
        }
    }

    private static int parseRequiredInt(HttpServletRequest request, String paramName, String message) {
        try {
            return ParamsUtil.requiredInt(request, paramName);
        } catch (ValidationException failure) {
            throw new BusinessException(message);
        }
    }

    private static Long tryParseLong(HttpServletRequest request, String paramName) {
        try {
            return ParamsUtil.longOrNull(request, paramName);
        } catch (ValidationException failure) {
            return null;
        }
    }

    private static EProductStatus parseStatus(String raw) {
        try {
            return EProductStatus.valueOf(raw.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException failure) {
            throw new BusinessException("Trạng thái sản phẩm không hợp lệ");
        }
    }

    private static String action(HttpServletRequest request) {
        return Objects.toString(request.getPathInfo(), "");
    }
}
