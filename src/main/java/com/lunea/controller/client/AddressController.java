package com.lunea.controller.client;

import com.lunea.controller.BaseController;
import com.lunea.dto.AddressDTO;
import com.lunea.dto.AddressFormDTO;
import com.lunea.dto.SessionUserDTO;
import com.lunea.exception.NotFoundException;
import com.lunea.service.AddressService;
import com.lunea.util.CheckoutDrafts;
import com.lunea.util.FlashUtil;
import com.lunea.util.ParamsUtil;
import com.lunea.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Objects;

@WebServlet({"/account/addresses", "/account/addresses/*"})
public class AddressController extends BaseController {
    private static final String BASE_PATH = "/account/addresses";
    private static final String CHECKOUT_PATH = "/account/checkout";

    private final AddressService addressService = new AddressService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        SessionUserDTO user = requireCustomer(req);
        setCheckoutDraft(req);
        String action = Objects.toString(req.getPathInfo(), "");
        switch (action) {
            case "" -> showList(req, resp, user.getId());
            case "/new" -> showNewForm(req, resp);
            case "/edit" -> showEditForm(req, resp, user.getId());
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        SessionUserDTO user = requireCustomer(req);
        setCheckoutDraft(req);
        String action = Objects.toString(req.getPathInfo(), "");
        if (("/create".equals(action) || "/update".equals(action))
                && "loadWards".equals(req.getParameter("action"))) {
            if ("/update".equals(action)) ParamsUtil.requiredLong(req, "id");
            showForm(req, resp);
            return;
        }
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

        SessionUserDTO user = currentUser(req);
        if (user == null) {
            super.showForm(req, resp);
            return;
        }

        Long provinceId = safeLongParam(req, "provinceId");
        if ("/update".equals(action)) {
            Long id = safeLongParam(req, "id");
            if (id == null) {
                resp.sendError(422);
                return;
            }
            try {
                req.setAttribute("address", addressService.getOwnedForEdit(user.getId(), id));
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
        return fromCheckout(req) ? BASE_PATH + "?from=checkout" + draftQuerySuffix(req) : BASE_PATH;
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
        Long provinceId = ParamsUtil.longOrNull(req, "provinceId");
        long addressId = addressService.create(customerId, form, provinceId);
        FlashUtil.success(req, "Thêm địa chỉ thành công");
        redirectAfterSave(req, resp, addressId);
    }

    private void update(HttpServletRequest req, HttpServletResponse resp, Long customerId) throws IOException {
        Long id = ParamsUtil.requiredLong(req, "id");
        AddressFormDTO form = AddressFormDTO.from(req);
        ValidationUtil.check(form);
        Long provinceId = ParamsUtil.longOrNull(req, "provinceId");
        long addressId = addressService.update(customerId, id, form, provinceId);
        FlashUtil.success(req, "Cập nhật địa chỉ thành công");
        redirectAfterSave(req, resp, addressId);
    }

    private void delete(HttpServletRequest req, HttpServletResponse resp, Long customerId) throws IOException {
        Long id = ParamsUtil.requiredLong(req, "id");
        addressService.delete(customerId, id);
        FlashUtil.success(req, "Đã xóa địa chỉ");
        resp.sendRedirect(req.getContextPath() + fallbackPath(req));
    }

    private void setDefault(HttpServletRequest req, HttpServletResponse resp, Long customerId) throws IOException {
        Long id = ParamsUtil.requiredLong(req, "id");
        addressService.setDefault(customerId, id);
        FlashUtil.success(req, "Đã cập nhật địa chỉ mặc định");
        resp.sendRedirect(req.getContextPath() + fallbackPath(req));
    }

    private void redirectAfterSave(HttpServletRequest req, HttpServletResponse resp, long addressId)
            throws IOException {
        String path = fromCheckout(req) ? CHECKOUT_PATH + "?addressId=" + addressId + draftQuerySuffix(req) : BASE_PATH;
        resp.sendRedirect(req.getContextPath() + path);
    }

    private boolean fromCheckout(HttpServletRequest req) {
        return "checkout".equals(req.getParameter("from"));
    }

    private void setCheckoutDraft(HttpServletRequest req) {
        if (fromCheckout(req)) {
            req.setAttribute("checkoutDraftId", CheckoutDrafts.parseId(req.getParameter("draft")));
        }
    }

    private String draftQuerySuffix(HttpServletRequest req) {
        Object draftId = req.getAttribute("checkoutDraftId");
        return draftId == null ? "" : "&draft=" + draftId;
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
