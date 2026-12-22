package com.lunea.controller.client;

import com.lunea.controller.BaseController;
import com.lunea.service.CatalogService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/home")
public final class HomeController extends BaseController {

    private static final int FEATURED_PRODUCTS_LIMIT = 8;
    private static final int FEATURED_CATEGORIES_LIMIT = 4;

    private final CatalogService catalogService = new CatalogService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("featuredProducts", catalogService.getFeaturedProducts(FEATURED_PRODUCTS_LIMIT));
        request.setAttribute("featuredCategories", catalogService.listFeaturedCategories(FEATURED_CATEGORIES_LIMIT));
        request.setAttribute("brands", catalogService.listAllBrands());
        request.setAttribute("skinTypes", catalogService.listAllSkinTypes());
        render(request, response, "client/home");
    }
}
