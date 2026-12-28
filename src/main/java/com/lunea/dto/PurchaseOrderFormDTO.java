package com.lunea.dto;

import com.lunea.exception.ValidationException;
import com.lunea.util.ParamsUtil;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class PurchaseOrderFormDTO {
    private static final BigDecimal MAX_UNIT_COST = new BigDecimal("9999999999999");

    private final Long supplierId;
    private final List<ItemInput> items;

    @Getter
    @AllArgsConstructor
    public static final class ItemInput {
        private final Long variantId;
        private final int quantity;
        private final BigDecimal unitCost;
    }

    public static PurchaseOrderFormDTO from(HttpServletRequest req) {
        Map<String, String> errors = new LinkedHashMap<>();
        Long supplierId = ParamsUtil.longOrNull(req, "supplierId");
        if (supplierId == null || supplierId <= 0) {
            errors.put("supplierId", "Vui lòng chọn nhà cung cấp");
        }

        String[] variantIds = req.getParameterValues("variantId");
        String[] quantities = req.getParameterValues("quantity");
        String[] unitCosts = req.getParameterValues("unitCost");

        List<ItemInput> parsedItems = new ArrayList<>();
        if (variantIds == null || variantIds.length == 0) {
            errors.put("items", "Phiếu nhập phải có ít nhất một dòng sản phẩm");
        } else {
            Set<Long> seenVariants = new HashSet<>();
            for (int i = 0; i < variantIds.length; i++) {
                String rawVariant = variantIds[i] == null ? "" : variantIds[i].trim();
                String rawQty = quantities != null && i < quantities.length && quantities[i] != null
                        ? quantities[i].trim() : "";
                String rawCost = unitCosts != null && i < unitCosts.length && unitCosts[i] != null
                        ? unitCosts[i].trim() : "";

                if (rawVariant.isEmpty() && rawQty.isEmpty() && rawCost.isEmpty()) {
                    continue;
                }
                try {
                    long variantId = Long.parseLong(rawVariant);
                    int qty = Integer.parseInt(rawQty);
                    BigDecimal cost = new BigDecimal(rawCost);
                    if (variantId <= 0) {
                        errors.put("items", "Biến thể sản phẩm không hợp lệ ở dòng " + (i + 1));
                        break;
                    }
                    if (!seenVariants.add(variantId)) {
                        errors.put("items", "Không được chọn trùng biến thể trong cùng phiếu nhập");
                        break;
                    }
                    if (qty <= 0) {
                        errors.put("items", "Số lượng nhập phải lớn hơn 0 ở dòng " + (i + 1));
                        break;
                    }
                    if (cost.compareTo(BigDecimal.ZERO) < 0) {
                        errors.put("items", "Đơn giá nhập không được âm ở dòng " + (i + 1));
                        break;
                    }
                    if (cost.compareTo(MAX_UNIT_COST) > 0 || cost.stripTrailingZeros().scale() > 0) {
                        errors.put("items", "Đơn giá nhập phải là số nguyên đồng, tối đa 13 chữ số ở dòng " + (i + 1));
                        break;
                    }
                    parsedItems.add(new ItemInput(variantId, qty, cost));
                } catch (NumberFormatException failure) {
                    errors.put("items", "Dữ liệu dòng hàng số " + (i + 1) + " không hợp lệ");
                    break;
                }
            }
            if (parsedItems.isEmpty() && !errors.containsKey("items")) {
                errors.put("items", "Phiếu nhập phải có ít nhất một dòng sản phẩm");
            }
        }

        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        return new PurchaseOrderFormDTO(supplierId, List.copyOf(parsedItems));
    }
}
