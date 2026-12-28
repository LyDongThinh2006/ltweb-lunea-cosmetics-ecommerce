package com.lunea.controller.admin;

import com.lunea.exception.ValidationException;
import com.lunea.util.ParamsUtil;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.function.BiFunction;

final class AdminPagination {
    private static final int PAGE_SIZE = 20;

    private AdminPagination() { }

    static int pageNumber(HttpServletRequest request) {
        try {
            Integer page = ParamsUtil.intOrNull(request, "page");
            if (page != null && page > 0 && page <= Integer.MAX_VALUE / PAGE_SIZE) {
                return page;
            }
        } catch (ValidationException invalidPage) {
            return 1;
        }
        return 1;
    }

    static <T> void expose(HttpServletRequest request, String attribute,
                           BiFunction<Integer, Integer, List<T>> loadPage) {
        int page = pageNumber(request);
        List<T> rows = loadPage.apply((page - 1) * PAGE_SIZE, PAGE_SIZE + 1);
        request.setAttribute(attribute, rows.subList(0, Math.min(rows.size(), PAGE_SIZE)));
        request.setAttribute("pageNumber", page);
        request.setAttribute("hasNext", rows.size() > PAGE_SIZE);
    }
}
