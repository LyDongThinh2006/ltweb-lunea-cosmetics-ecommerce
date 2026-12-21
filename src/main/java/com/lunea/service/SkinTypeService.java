package com.lunea.service;

import com.lunea.dao.SkinTypeDAO;
import com.lunea.dto.SkinTypeDTO;
import com.lunea.dto.SkinTypeFormDTO;
import com.lunea.entity.SkinTypeEntity;
import com.lunea.exception.BusinessException;
import com.lunea.exception.ValidationException;
import com.lunea.util.TransactionUtil;
import java.util.List;
import java.util.Map;
import org.hibernate.exception.ConstraintViolationException;

public class SkinTypeService {
    private final SkinTypeDAO skinTypeDao = new SkinTypeDAO();

    public List<SkinTypeDTO> findAll() {
        return TransactionUtil.execute(em ->
            skinTypeDao.findAll(em).stream()
                .map(SkinTypeDTO::from)
                .toList()
        );
    }

    public SkinTypeDTO getById(Long id) {
        return TransactionUtil.execute(em -> SkinTypeDTO.from(skinTypeDao.requireById(em, id)));
    }

    public Long create(SkinTypeFormDTO form) {
        try {
            return TransactionUtil.execute(em -> {
                if (skinTypeDao.existsByName(em, form.name())) {
                    throw duplicateNameError();
                }
                SkinTypeEntity skinType = new SkinTypeEntity(form.name(), form.description());
                skinTypeDao.create(em, skinType);
                em.flush();
                return skinType.getId();
            });
        } catch (RuntimeException failure) {
            if (isConstraintViolation(failure)) {
                throw duplicateNameError();
            }
            throw failure;
        }
    }

    public void update(Long id, SkinTypeFormDTO form) {
        try {
            TransactionUtil.execute(em -> {
                SkinTypeEntity skinType = skinTypeDao.requireById(em, id);
                if (skinTypeDao.existsByNameExcludingId(em, form.name(), id)) {
                    throw duplicateNameError();
                }
                skinType.update(form.name(), form.description());
                return null;
            });
        } catch (RuntimeException failure) {
            if (isConstraintViolation(failure)) {
                throw duplicateNameError();
            }
            throw failure;
        }
    }

    public void delete(Long id) {
        try {
            TransactionUtil.execute(em -> {
                SkinTypeEntity skinType = skinTypeDao.requireById(em, id);
                if (skinTypeDao.hasProducts(em, id)) {
                    throw new BusinessException("Không thể xóa loại da đang được sản phẩm sử dụng");
                }
                skinTypeDao.delete(em, skinType);
                return null;
            });
        } catch (RuntimeException failure) {
            if (isConstraintViolation(failure)) {
                throw new BusinessException("Không thể xóa loại da đang được sử dụng");
            }
            throw failure;
        }
    }

    private static ValidationException duplicateNameError() {
        return new ValidationException(Map.of("name", "Tên loại da đã tồn tại"));
    }

    private static boolean isConstraintViolation(Throwable error) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof ConstraintViolationException) {
                return true;
            }
        }
        return false;
    }
}
