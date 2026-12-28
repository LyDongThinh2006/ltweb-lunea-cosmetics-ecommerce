package com.lunea.controller.admin;

import com.lunea.controller.BaseController;
import com.lunea.dto.AttributeDTO;
import com.lunea.dto.AttributeFormDTO;
import com.lunea.dto.AttributeValueFormDTO;
import com.lunea.exception.BusinessException;
import com.lunea.exception.NotFoundException;
import com.lunea.exception.ValidationException;
import com.lunea.service.AttributeService;
import com.lunea.util.FlashUtil;
import com.lunea.util.ParamsUtil;
import com.lunea.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Objects;

@WebServlet({"/admin/attributes", "/admin/attributes/*"})
public final class AdminAttributeController extends BaseController {
    private final AttributeService attributeService = new AttributeService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        switch (action(request)) {
            case "", "/" -> showList(request, response);
            case "/new" -> showNewForm(request, response);
            case "/edit" -> showEditForm(request, response);
            default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        switch (action(request)) {
            case "/create" -> createAttribute(request, response);
            case "/update" -> updateAttribute(request, response);
            case "/delete" -> deleteAttribute(request, response);
            case "/values/create" -> createValue(request, response);
            case "/values/update" -> updateValue(request, response);
            case "/values/delete" -> deleteValue(request, response);
            default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void showForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String currentAction = action(request);
        boolean valueAction = currentAction.startsWith("/values/");
        boolean isEdit = "/update".equals(currentAction) || valueAction;
        if (isEdit) {
            Long attrId = valueAction
                ? tryParseLong(request, "attributeId")
                : tryParseLong(request, "id");
            if (attrId != null) {
                try {
                    loadAttribute(request, attrId, "/values/update".equals(currentAction)
                            ? tryParseLong(request, "id") : null);
                } catch (NotFoundException ignored) {
                    // Đã có lỗi validation; vẫn render lại form.
                }
            }
        }
        request.setAttribute("isEdit", isEdit);
        request.setAttribute("formAction", isEdit ? "/admin/attributes/update" : "/admin/attributes/create");
        render(request, response, "admin/attribute-form");
    }

    @Override
    protected String fallbackPath(HttpServletRequest request) {
        String currentAction = action(request);
        if (currentAction.startsWith("/values/")) {
            Long attributeId = tryParseLong(request, "attributeId");
            if (attributeId != null) {
                return "/admin/attributes/edit?id=" + attributeId;
            }
        } else if ("/update".equals(currentAction)) {
            Long id = tryParseLong(request, "id");
            if (id != null) {
                return "/admin/attributes/edit?id=" + id;
            }
        }
        return "/admin/attributes";
    }

    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("attributes", attributeService.findAll());
        render(request, response, "admin/attribute-list");
    }

    private void showNewForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("isEdit", false);
        request.setAttribute("formAction", "/admin/attributes/create");
        render(request, response, "admin/attribute-form");
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long id = parseRequiredId(request, "id", "Mã thuộc tính không hợp lệ");
        loadAttribute(request, id, ParamsUtil.longOrNull(request, "valueId"));
        request.setAttribute("isEdit", true);
        request.setAttribute("formAction", "/admin/attributes/update");
        render(request, response, "admin/attribute-form");
    }

    private void loadAttribute(HttpServletRequest request, Long id, Long valueId) {
        AttributeDTO attribute = attributeService.getById(id);
        request.setAttribute("attribute", attribute);
        if (valueId != null) {
            request.setAttribute("editingValue", attribute.getValues().stream()
                    .filter(value -> valueId.equals(value.getId()))
                    .findFirst()
                    .orElseThrow(() -> new NotFoundException("Không tìm thấy giá trị thuộc tính")));
        }
    }

    private void createAttribute(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        AttributeFormDTO form = AttributeFormDTO.from(request);
        ValidationUtil.check(form);
        Long id = attributeService.createAttribute(form);
        FlashUtil.success(request, "Thêm thuộc tính thành công. Bạn có thể thêm các giá trị bên dưới.");
        response.sendRedirect(request.getContextPath() + "/admin/attributes/edit?id=" + id);
    }

    private void updateAttribute(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        AttributeFormDTO form = AttributeFormDTO.from(request);
        if (form.id() == null) {
            throw new BusinessException("Thiếu mã thuộc tính cần cập nhật");
        }
        ValidationUtil.check(form);
        attributeService.updateAttribute(form.id(), form);
        FlashUtil.success(request, "Cập nhật tên thuộc tính thành công");
        response.sendRedirect(request.getContextPath() + "/admin/attributes/edit?id=" + form.id());
    }

    private void deleteAttribute(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        Long id = parseRequiredId(request, "id", "Mã thuộc tính không hợp lệ");
        attributeService.deleteAttribute(id);
        FlashUtil.success(request, "Xóa thuộc tính thành công");
        response.sendRedirect(request.getContextPath() + "/admin/attributes");
    }

    private void createValue(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        AttributeValueFormDTO form = AttributeValueFormDTO.from(request);
        ValidationUtil.check(form);
        attributeService.createValue(form);
        FlashUtil.success(request, "Thêm giá trị thuộc tính thành công");
        response.sendRedirect(request.getContextPath() + "/admin/attributes/edit?id=" + form.getAttributeId());
    }

    private void updateValue(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long valueId = parseRequiredId(request, "id", "Mã giá trị thuộc tính không hợp lệ");
        AttributeValueFormDTO form = AttributeValueFormDTO.from(request);
        ValidationUtil.check(form);
        attributeService.updateValue(valueId, form);
        FlashUtil.success(request, "Cập nhật giá trị thuộc tính thành công");
        response.sendRedirect(request.getContextPath() + "/admin/attributes/edit?id=" + form.getAttributeId());
    }

    private void deleteValue(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        Long valueId = parseRequiredId(request, "id", "Mã giá trị thuộc tính không hợp lệ");
        Long attributeId = attributeService.deleteValue(valueId);
        FlashUtil.success(request, "Xóa giá trị thuộc tính thành công");
        response.sendRedirect(request.getContextPath() + "/admin/attributes/edit?id=" + attributeId);
    }

    private static Long parseRequiredId(HttpServletRequest request, String paramName, String message) {
        try {
            return ParamsUtil.requiredLong(request, paramName);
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

    private static String action(HttpServletRequest request) {
        return Objects.toString(request.getPathInfo(), "");
    }
}
