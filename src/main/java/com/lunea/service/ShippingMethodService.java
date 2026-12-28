package com.lunea.service;

import com.lunea.dao.OrderDAO;
import com.lunea.dao.ShippingMethodDAO;
import com.lunea.dto.ShippingMethodDTO;
import com.lunea.dto.ShippingMethodFormDTO;
import com.lunea.entity.ShippingMethodEntity;
import com.lunea.exception.BusinessException;
import com.lunea.exception.NotFoundException;
import com.lunea.exception.ValidationException;
import com.lunea.util.TransactionUtil;
import java.util.List;
import java.util.Map;

public class ShippingMethodService {
    private final ShippingMethodDAO shippingMethodDAO = new ShippingMethodDAO();
    private final OrderDAO orderDAO = new OrderDAO();

    public List<ShippingMethodDTO> findAll() {
        return findPage(0, Integer.MAX_VALUE);
    }

    public List<ShippingMethodDTO> findPage(int offset, int limit) {
        return TransactionUtil.readSnapshot(em -> shippingMethodDAO.findPage(em, offset, limit)
                .stream()
                .map(method -> ShippingMethodDTO.from(
                        method, orderDAO.existsByShippingMethodId(em, method.getId())))
                .toList());
    }

    public ShippingMethodDTO getById(Long id) {
        return TransactionUtil.readSnapshot(em -> {
            ShippingMethodEntity method = shippingMethodDAO.findById(em, id)
                    .orElseThrow(() -> new NotFoundException("Không tìm thấy phương thức vận chuyển"));
            return ShippingMethodDTO.from(method, orderDAO.existsByShippingMethodId(em, id));
        });
    }

    public Long create(ShippingMethodFormDTO form) {
        validateWholeFee(form);
        return TransactionUtil.execute(em -> {
            if (shippingMethodDAO.existsByName(em, form.getName(), null)) {
                throw new ValidationException(Map.of("name", "Tên phương thức vận chuyển đã tồn tại"));
            }
            ShippingMethodEntity method = ShippingMethodEntity.create(
                    form.getName(), form.getBaseFee(), form.getEstimatedDays(), form.isActive());
            em.persist(method);
            em.flush();
            return method.getId();
        });
    }

    public void update(Long id, ShippingMethodFormDTO form) {
        TransactionUtil.execute(em -> {
            ShippingMethodEntity method = shippingMethodDAO.lockById(em, id)
                    .orElseThrow(() -> new NotFoundException("Không tìm thấy phương thức vận chuyển"));
            boolean referenced = orderDAO.existsByShippingMethodId(em, id);
            if (referenced) {
                boolean coreChanged = !method.getName().equalsIgnoreCase(form.getName().trim())
                        || method.getBaseFee().compareTo(form.getBaseFee()) != 0
                        || method.getEstimatedDays() != form.getEstimatedDays();
                if (coreChanged) {
                    throw new BusinessException(
                            "Phương thức vận chuyển đã có đơn hàng tham chiếu; chỉ có thể bật/tắt, hãy tạo bản mới nếu muốn đổi tên hoặc phí");
                }
                method.setActive(form.isActive());
                return null;
            }
            validateWholeFee(form);
            if (shippingMethodDAO.existsByName(em, form.getName(), id)) {
                throw new ValidationException(Map.of("name", "Tên phương thức vận chuyển đã tồn tại"));
            }
            method.update(form.getName(), form.getBaseFee(), form.getEstimatedDays(), form.isActive());
            return null;
        });
    }

    public void toggleActive(Long id) {
        TransactionUtil.execute(em -> {
            ShippingMethodEntity method = shippingMethodDAO.lockById(em, id)
                    .orElseThrow(() -> new NotFoundException("Không tìm thấy phương thức vận chuyển"));
            method.setActive(!method.isActive());
            return null;
        });
    }

    private static void validateWholeFee(ShippingMethodFormDTO form) {
        if (form.getBaseFee() != null && form.getBaseFee().stripTrailingZeros().scale() > 0) {
            throw new ValidationException(Map.of("baseFee", "Phí vận chuyển phải là số nguyên đồng"));
        }
    }
}
