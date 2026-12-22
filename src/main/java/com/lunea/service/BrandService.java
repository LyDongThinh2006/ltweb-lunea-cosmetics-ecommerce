package com.lunea.service;

import com.lunea.dao.BrandDAO;
import com.lunea.dto.BrandDTO;
import com.lunea.dto.BrandFormDTO;
import com.lunea.entity.BrandEntity;
import com.lunea.exception.BusinessException;
import com.lunea.exception.ValidationException;
import com.lunea.util.TransactionUtil;
import java.util.List;
import java.util.Map;
import org.hibernate.exception.ConstraintViolationException;

public class BrandService {
    private final BrandDAO brandDAO = new BrandDAO();

    public List<BrandDTO> findAll() {
        return TransactionUtil.execute(em -> brandDAO.findAll(em)
                .stream()
                .map(BrandDTO::from)
                .toList());
    }

    public BrandDTO getById(Long id) {
        return TransactionUtil.execute(em -> BrandDTO.from(brandDAO.requireById(em, id)));
    }

    public Long create(BrandFormDTO form) {
        try {
            return TransactionUtil.execute(em -> {
                if (brandDAO.existsByName(em, form.getName())) {
                    throw duplicateNameError();
                }
                BrandEntity brand = new BrandEntity(
                        form.getName(),
                        form.getOrigin(),
                        form.getLogoUrl(),
                        form.getDescription());
                brandDAO.create(em, brand);
                em.flush();
                return brand.getId();
            });
        } catch (RuntimeException failure) {
            if (isConstraintViolation(failure, "23505")) {
                throw duplicateNameError();
            }
            throw failure;
        }
    }

    public void update(Long id, BrandFormDTO form) {
        try {
            TransactionUtil.execute(em -> {
                BrandEntity brand = brandDAO.requireById(em, id);
                if (brandDAO.existsByNameExcludingId(em, form.getName(), id)) {
                    throw duplicateNameError();
                }
                brand.update(form.getName(), form.getOrigin(), form.getLogoUrl(), form.getDescription());
                return null;
            });
        } catch (RuntimeException failure) {
            if (isConstraintViolation(failure, "23505")) {
                throw duplicateNameError();
            }
            throw failure;
        }
    }

    public void delete(Long id) {
        try {
            TransactionUtil.execute(em -> {
                BrandEntity brand = brandDAO.requireById(em, id);
                if (brandDAO.hasProducts(em, id)) {
                    throw new BusinessException("Không thể xóa thương hiệu đang có sản phẩm");
                }
                brandDAO.delete(em, brand);
                return null;
            });
        } catch (RuntimeException failure) {
            if (isConstraintViolation(failure, "23503")) {
                throw new BusinessException("Không thể xóa thương hiệu đang có sản phẩm");
            }
            throw failure;
        }
    }

    private static boolean isConstraintViolation(Throwable error, String sqlState) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof ConstraintViolationException violation
                    && (sqlState == null || sqlState.equals(violation.getSQLState()))) {
                return true;
            }
        }
        return false;
    }

    private static ValidationException duplicateNameError() {
        return new ValidationException(Map.of("name", "Tên thương hiệu đã tồn tại"));
    }
}
