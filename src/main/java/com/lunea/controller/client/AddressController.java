package com.lunea.controller.client;

import com.lunea.controller.BaseController;
import com.lunea.dto.AddressDTO;
import com.lunea.dto.AddressFormDTO;
import com.lunea.dto.SessionUserDTO;
import com.lunea.exception.ForbiddenException;
import com.lunea.exception.NotFoundException;
import com.lunea.service.AddressService;
import com.lunea.util.FlashUtil;
import com.lunea.util.ParamsUtil;
import com.lunea.util.SessionUtil;
import com.lunea.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

@WebServlet({"/account/addresses", "/account/addresses/*"})
public class AddressController extends BaseController {
    private static final String BASE_PATH = "/account/addresses";

    private final AddressService addressService = new AddressService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        SessionUserDTO user = requireCustomer(req, resp);
        if (user == null) {
            return;
        }
        String action = Objects.toString(req.getPathInfo(), "");
        switch (action) {
            case "" -> showList(req, resp, user.getId());
            case "/new" -> showNewForm(req, resp);
            case "/edit" -> showEditForm(req, resp, user.getId());
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        SessionUserDTO user = requireCustomer(req, resp);
        if (user == null) {
            return;
        }
        String action = Objects.toString(req.getPathInfo(), "");
        switch (action) {
            case "/create" -> create(req, resp, user.getId());
            case "/update" -> update(req, resp, user.getId());
            case "/delete" -> delete(req, resp, user.getId());
            case "/default" -> setDefault(req, resp, user.getId());
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void showForm(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = Objects.toString(req.getPathInfo(), "");
        if (!"/create".equals(action) && !"/update".equals(action)) {
            super.showForm(req, resp);
            return;
        }

        SessionUserDTO user = SessionUtil.currentUser(req);
        Long provinceId = safeLongParam(req, "provinceId");
        if ("/update".equals(action)) {
            Long id = safeLongParam(req, "id");
            if (id == null || user == null) {
                super.showForm(req, resp);
                return;
            }
            try {
                AddressDTO existing = addressService.getOwnedForEdit(user.getId(), id);
                req.setAttribute("address", existing);
                if (provinceId == null) {
                    provinceId = existing.getProvinceId();
                }
            } catch (NotFoundException ignored) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
        }

        req.setAttribute("activeTab", "addresses");
        req.setAttribute("provinces", addressService.listProvinces());
        if (provinceId != null) {
            req.setAttribute("wards", addressService.listChildRegions(provinceId));
        }
        render(req, resp, "client/address-form");
    }

    @Override
    protected String fallbackPath(HttpServletRequest req) {
        return BASE_PATH;
    }

    private void showList(HttpServletRequest req, HttpServletResponse resp, Long customerId)
        throws ServletException, IOException {
        req.setAttribute("activeTab", "addresses");
        req.setAttribute("addresses", addressService.list(customerId));
        render(req, resp, "client/address-list");
    }

    private void showNewForm(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("activeTab", "addresses");
        req.setAttribute("provinces", addressService.listProvinces());
        render(req, resp, "client/address-form");
    }

    private void showEditForm(HttpServletRequest req, HttpServletResponse resp, Long customerId)
        throws ServletException, IOException {
        Long id = ParamsUtil.requiredLong(req, "id");
        AddressDTO address = addressService.getOwnedForEdit(customerId, id);
        req.setAttribute("activeTab", "addresses");
        req.setAttribute("address", address);
        req.setAttribute("provinces", addressService.listProvinces());
        if (address.getProvinceId() != null) {
            req.setAttribute("wards", addressService.listChildRegions(address.getProvinceId()));
        }
        render(req, resp, "client/address-form");
    }

    private void create(HttpServletRequest req, HttpServletResponse resp, Long customerId) throws IOException {
        AddressFormDTO form = AddressFormDTO.from(req);
        ValidationUtil.check(form);
        addressService.create(customerId, form);
        FlashUtil.success(req, "Thêm địa chỉ thành công");
        resp.sendRedirect(req.getContextPath() + BASE_PATH);
    }

    private void update(HttpServletRequest req, HttpServletResponse resp, Long customerId) throws IOException {
        Long id = ParamsUtil.requiredLong(req, "id");
        AddressFormDTO form = AddressFormDTO.from(req);
        ValidationUtil.check(form);
        addressService.update(customerId, id, form);
        FlashUtil.success(req, "Cập nhật địa chỉ thành công");
        resp.sendRedirect(req.getContextPath() + BASE_PATH);
    }

    private void delete(HttpServletRequest req, HttpServletResponse resp, Long customerId) throws IOException {
        Long id = ParamsUtil.requiredLong(req, "id");
        addressService.delete(customerId, id);
        FlashUtil.success(req, "Đã xóa địa chỉ");
        resp.sendRedirect(req.getContextPath() + BASE_PATH);
    }

    private void setDefault(HttpServletRequest req, HttpServletResponse resp, Long customerId) throws IOException {
        Long id = ParamsUtil.requiredLong(req, "id");
        addressService.setDefault(customerId, id);
        FlashUtil.success(req, "Đã cập nhật địa chỉ mặc định");
        resp.sendRedirect(req.getContextPath() + BASE_PATH);
    }

    private SessionUserDTO requireCustomer(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        SessionUserDTO user = SessionUtil.currentUser(req);
        if (user == null) {
            String back = URLEncoder.encode(BASE_PATH, StandardCharsets.UTF_8);
            resp.sendRedirect(req.getContextPath() + "/auth/login?returnUrl=" + back);
            return null;
        }
        if (!user.isCustomer()) {
            throw new ForbiddenException();
        }
        return user;
    }

    private Long safeLongParam(HttpServletRequest req, String name) {
        String raw = ParamsUtil.trimmed(req, name);
        if (raw.isEmpty()) {
            return null;
        }
        try {
            return Long.valueOf(raw);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }
}
