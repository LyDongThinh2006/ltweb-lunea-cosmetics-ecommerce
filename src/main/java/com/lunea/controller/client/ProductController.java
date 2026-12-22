package com.lunea.controller.client;

import com.lunea.controller.BaseController;
import com.lunea.dto.PageResult;
import com.lunea.dto.ProductCardDTO;
import com.lunea.dto.ProductDetailDTO;
import com.lunea.dto.ProductFilterDTO;
import com.lunea.service.CatalogService;
import com.lunea.util.ParamsUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet({ "/products", "/product" })
public final class ProductController extends BaseController {

    private static final int RELATED_PRODUCTS_LIMIT = 4;

    private final CatalogService catalogService = new CatalogService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if ("/product".equals(request.getServletPath())) {
            showProductDetail(request, response);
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
        request.setAttribute("categories", catalogService.listAllCategories());
        request.setAttribute("brands", catalogService.listAllBrands());
        request.setAttribute("skinTypes", catalogService.listAllSkinTypes());

        render(request, response, "client/product-list");
    }

    private void showProductDetail(HttpServletRequest request, HttpServletResponse response)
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

        render(request, response, "client/product-detail");
    }
}
