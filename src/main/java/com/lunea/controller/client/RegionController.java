package com.lunea.controller.client;

import com.lunea.dto.RegionDTO;
import com.lunea.exception.ValidationException;
import com.lunea.service.AddressService;
import com.lunea.util.ParamsUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/api/regions")
public class RegionController extends HttpServlet {
    private final AddressService addressService = new AddressService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
        throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        try {
            Long parentId = ParamsUtil.longOrNull(request, "parentId");
            List<RegionDTO> regions = parentId == null
                ? addressService.listProvinces()
                : addressService.listChildRegions(parentId);

            response.getWriter().write(toJson(regions));
        } catch (ValidationException failure) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(
                "{\"code\":\"BAD_REQUEST\",\"message\":\"parentId không hợp lệ\","
                    + "\"errors\":{\"parentId\":\"parentId không hợp lệ\"}}");
        }
    }

    public static String toJson(List<RegionDTO> regions) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < regions.size(); i++) {
            RegionDTO region = regions.get(i);
            if (i > 0) {
                sb.append(',');
            }
            sb.append("{\"id\":").append(region.getId())
                .append(",\"name\":\"").append(escapeJson(region.getName()))
                .append("\",\"level\":").append(region.getLevel())
                .append('}');
        }
        sb.append(']');
        return sb.toString();
    }

    private static String escapeJson(String value) {
        StringBuilder out = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                default -> out.append(c);
            }
        }
        return out.toString();
    }
}
