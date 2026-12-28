package com.lunea.service;

import com.lunea.dao.CouponDAO;
import com.lunea.dao.OrderDAO;
import com.lunea.dto.CouponDTO;
import com.lunea.dto.CouponFormDTO;
import com.lunea.entity.CouponEntity;
import com.lunea.entity.enums.EDiscountType;
import com.lunea.exception.BusinessException;
import com.lunea.exception.NotFoundException;
import com.lunea.exception.ValidationException;
import com.lunea.util.TransactionUtil;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class CouponService {
    private final CouponDAO couponDAO = new CouponDAO();
    private final OrderDAO orderDAO = new OrderDAO();

    public List<CouponDTO> findAll() {
        return findPage(0, Integer.MAX_VALUE);
    }

    public List<CouponDTO> findPage(int offset, int limit) {
        return TransactionUtil.readSnapshot(em -> couponDAO.findPage(em, offset, limit)
                .stream()
                .map(c -> CouponDTO.from(c, orderDAO.existsByCouponId(em, c.getId())))
                .toList());
    }

    public CouponDTO getById(Long id) {
        return TransactionUtil.readSnapshot(em -> {
            CouponEntity coupon = couponDAO.findById(em, id)
                    .orElseThrow(() -> new NotFoundException("Không tìm thấy mã giảm giá"));
            return CouponDTO.from(coupon, orderDAO.existsByCouponId(em, id));
        });
    }

    public Long create(CouponFormDTO form) {
        validateBusinessFields(form);
        validateFixedAmount(form);
        return TransactionUtil.execute(em -> {
            if (couponDAO.existsByCode(em, form.getCode(), null)) {
                throw new ValidationException(Map.of("code", "Mã giảm giá đã tồn tại"));
            }
            CouponEntity coupon = CouponEntity.create(
                    form.getCode(),
                    form.getDiscountType(),
                    form.getDiscountValue(),
                    form.getMinOrderValue(),
                    form.getStartDate(),
                    form.getEndDate(),
                    form.getUsageLimit(),
                    form.isActive());
            em.persist(coupon);
            em.flush();
            return coupon.getId();
        });
    }

    public void update(Long id, CouponFormDTO form) {
        validateBusinessFields(form);
        TransactionUtil.execute(em -> {
            CouponEntity coupon = couponDAO.lockById(em, id)
                    .orElseThrow(() -> new NotFoundException("Không tìm thấy mã giảm giá"));
            if (form.getVersion() != null && coupon.getVersion() != form.getVersion()) {
                throw new BusinessException("Mã giảm giá vừa được cập nhật, vui lòng tải lại trang");
            }
            boolean referenced = orderDAO.existsByCouponId(em, id);
            if (referenced) {
                boolean immutableChanged = !Objects.equals(coupon.getCode(), form.getCode())
                        || coupon.getDiscountType() != form.getDiscountType()
                        || coupon.getDiscountValue().compareTo(form.getDiscountValue()) != 0
                        || coupon.getMinOrderValue().compareTo(form.getMinOrderValue()) != 0
                        || !Objects.equals(coupon.getStartDate(), form.getStartDate())
                        || !Objects.equals(coupon.getEndDate(), form.getEndDate());
                if (immutableChanged) {
                    throw new BusinessException(
                            "Mã giảm giá đã được đơn hàng tham chiếu; chỉ được bật/tắt hoặc điều chỉnh giới hạn lượt");
                }
                coupon.updateReferenced(form.getUsageLimit(), form.isActive());
                return null;
            }
            validateFixedAmount(form);
            if (couponDAO.existsByCode(em, form.getCode(), id)) {
                throw new ValidationException(Map.of("code", "Mã giảm giá đã tồn tại"));
            }
            coupon.updateFull(
                    form.getCode(),
                    form.getDiscountType(),
                    form.getDiscountValue(),
                    form.getMinOrderValue(),
                    form.getStartDate(),
                    form.getEndDate(),
                    form.getUsageLimit(),
                    form.isActive());
            return null;
        });
    }

    public void toggleActive(Long id) {
        TransactionUtil.execute(em -> {
            CouponEntity coupon = couponDAO.lockById(em, id)
                    .orElseThrow(() -> new NotFoundException("Không tìm thấy mã giảm giá"));
            coupon.updateReferenced(coupon.getUsageLimit(), !coupon.isActive());
            return null;
        });
    }

    private static void validateBusinessFields(CouponFormDTO form) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (form.getDiscountType() == EDiscountType.PERCENTAGE
                && form.getDiscountValue() != null
                && form.getDiscountValue().compareTo(BigDecimal.valueOf(100)) > 0) {
            errors.put("discountValue", "Giảm theo phần trăm không được vượt quá 100%");
        }
        if (form.getStartDate() != null && form.getEndDate() != null
                && !form.getStartDate().isBefore(form.getEndDate())) {
            errors.put("endDate", "Thời gian kết thúc phải sau thời gian bắt đầu");
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }

    private static void validateFixedAmount(CouponFormDTO form) {
        if (form.getDiscountType() == EDiscountType.FIXED_AMOUNT && form.getDiscountValue() != null
                && form.getDiscountValue().stripTrailingZeros().scale() > 0) {
            throw new ValidationException(Map.of("discountValue", "Giá trị giảm cố định phải là số nguyên đồng"));
        }
    }
}
