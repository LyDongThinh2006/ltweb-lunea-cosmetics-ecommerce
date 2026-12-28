package com.lunea.controller.client;

import com.lunea.controller.BaseController;
import com.lunea.dto.BrandDTO;
import com.lunea.dto.CategoryDTO;
import com.lunea.dto.PageResult;
import com.lunea.dto.ProductCardDTO;
import com.lunea.dto.ProductDetailDTO;
import com.lunea.dto.ProductFilterDTO;
import com.lunea.dto.SessionUserDTO;
import com.lunea.dto.SkinTypeDTO;
import com.lunea.service.CatalogService;
import com.lunea.service.ReviewService;
import com.lunea.service.WishlistService;
import com.lunea.util.ParamsUtil;
import com.lunea.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

@WebServlet({ "/products", "/product" })
public final class ProductController extends BaseController {

    private static final int RELATED_PRODUCTS_LIMIT = 4;

    private final CatalogService catalogService = new CatalogService();
    private final ReviewService reviewService = new ReviewService();
    private final WishlistService wishlistService = new WishlistService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        SessionUserDTO user = SessionUtil.currentUser(request);
        Long customerId = user != null && user.isCustomer() ? user.getId() : null;
        if (customerId != null) {
            response.setHeader("Cache-Control", "no-store");
            request.setAttribute("wishlistProductIds", wishlistService.findProductIds(customerId));
        }
        if ("/product".equals(request.getServletPath())) {
            showProductDetail(request, response, customerId);
            return;
        }
        showProductList(request, response);
    }

    private void showProductList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ProductFilterDTO filter = ProductFilterDTO.from(request);
        PageResult<ProductCardDTO> page = catalogService.searchProducts(filter);

        request.setAttribute("page", page);
        request.setAttribute("filter", filter);
        List<CategoryDTO> categories = catalogService.listAllCategories();
        List<BrandDTO> brands = catalogService.listAllBrands();
        List<SkinTypeDTO> skinTypes = catalogService.listAllSkinTypes();
        request.setAttribute("categories", categories);
        request.setAttribute("brands", brands);
        request.setAttribute("skinTypes", skinTypes);
        request.setAttribute("chips", filterChips(filter, categories, brands, skinTypes));

        if (filter.isPriceRangeInvalid()) {
            response.setStatus(422);
        }
        render(request, response, "client/product-list");
    }

    private static Map<String, String> filterChips(ProductFilterDTO filter, List<CategoryDTO> categories,
            List<BrandDTO> brands, List<SkinTypeDTO> skinTypes) {
        Map<String, String> chips = new LinkedHashMap<>();
        if (filter.getKeyword() != null) chips.put("keyword", filter.getKeyword());
        addOption(chips, "categoryId", filter.getCategoryId(), categories, CategoryDTO::getId, CategoryDTO::getName);
        addOption(chips, "brandId", filter.getBrandId(), brands, BrandDTO::getId, BrandDTO::getName);
        addOption(chips, "skinTypeId", filter.getSkinTypeId(), skinTypes, SkinTypeDTO::getId, SkinTypeDTO::getName);
        if (filter.getMinPrice() != null) chips.put("minPrice", "Từ " + filter.getMinPrice().toPlainString() + " ₫");
        if (filter.getMaxPrice() != null) chips.put("maxPrice", "Đến " + filter.getMaxPrice().toPlainString() + " ₫");
        return chips;
    }

    private static <T> void addOption(Map<String, String> chips, String key, Long id, List<T> options,
            Function<T, Long> identifier, Function<T, String> label) {
        if (id == null) return;
        String name = options.stream().filter(option -> id.equals(identifier.apply(option))).map(label)
                .findFirst().orElse("Bộ lọc #" + id);
        chips.put(key, name);
    }

    private void showProductDetail(HttpServletRequest request, HttpServletResponse response, Long customerId)
            throws ServletException, IOException {
        String slug = ParamsUtil.trimmed(request, "slug");
        ProductDetailDTO product = catalogService.getProductDetail(slug);
        List<ProductCardDTO> relatedProducts = catalogService.getRelatedProducts(
                product.getCategoryId(),
                product.getId(),
                RELATED_PRODUCTS_LIMIT
        );

        request.setAttribute("product", product);
        request.setAttribute("relatedProducts", relatedProducts);
        request.setAttribute("reviews", reviewService.listVisibleByProduct(product.getId()));
        request.setAttribute("canReview", customerId != null && reviewService.canReview(customerId, product.getId()));

        render(request, response, "client/product-detail");
    }
}
