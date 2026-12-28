package com.lunea.service;

import com.lunea.dao.AttributeDAO;
import com.lunea.dto.AttributeDTO;
import com.lunea.dto.AttributeFormDTO;
import com.lunea.dto.AttributeValueFormDTO;
import com.lunea.entity.ProductAttributeEntity;
import com.lunea.entity.ProductAttributeValueEntity;
import com.lunea.exception.BusinessException;
import com.lunea.exception.NotFoundException;
import com.lunea.exception.ValidationException;
import com.lunea.util.TransactionUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.hibernate.exception.ConstraintViolationException;

public class AttributeService {
    private final AttributeDAO attributeDao = new AttributeDAO();

    public List<AttributeDTO> findAll() {
        return TransactionUtil.execute(em -> {
            List<ProductAttributeEntity> attributes = attributeDao.findAllAttributes(em);
            List<ProductAttributeValueEntity> allValues = attributeDao.findAllValuesWithAttribute(em);
            Map<Long, List<ProductAttributeValueEntity>> valuesByAttrId = new HashMap<>();
            for (ProductAttributeValueEntity value : allValues) {
                valuesByAttrId
                    .computeIfAbsent(value.getAttribute().getId(), key -> new ArrayList<>())
                    .add(value);
            }
            return attributes.stream()
                .map(attr -> AttributeDTO.from(attr, valuesByAttrId.getOrDefault(attr.getId(), List.of())))
                .toList();
        });
    }

    public AttributeDTO getById(Long id) {
        return TransactionUtil.execute(em -> {
            ProductAttributeEntity attribute = attributeDao.requireAttributeById(em, id);
            List<ProductAttributeValueEntity> values = attributeDao.findValuesByAttributeId(em, id);
            return AttributeDTO.from(attribute, values);
        });
    }

    public Long createAttribute(AttributeFormDTO form) {
        try {
            return TransactionUtil.execute(em -> {
                if (attributeDao.existsAttributeByName(em, form.name())) {
                    throw duplicateNameError();
                }
                ProductAttributeEntity attribute = new ProductAttributeEntity(form.name());
                attributeDao.createAttribute(em, attribute);
                em.flush();
                return attribute.getId();
            });
        } catch (RuntimeException failure) {
            if (isConstraintViolation(failure)) {
                throw duplicateNameError();
            }
            throw failure;
        }
    }

    public void updateAttribute(Long id, AttributeFormDTO form) {
        try {
            TransactionUtil.execute(em -> {
                ProductAttributeEntity attribute = attributeDao.requireAttributeById(em, id);
                if (attributeDao.existsAttributeByNameExcludingId(em, form.name(), id)) {
                    throw duplicateNameError();
                }
                attribute.update(form.name());
                return null;
            });
        } catch (RuntimeException failure) {
            if (isConstraintViolation(failure)) {
                throw duplicateNameError();
            }
            throw failure;
        }
    }

    public void deleteAttribute(Long id) {
        try {
            TransactionUtil.execute(em -> {
                ProductAttributeEntity attribute = attributeDao.requireAttributeById(em, id);
                if (attributeDao.hasValues(em, id)) {
                    throw new BusinessException("Không thể xóa thuộc tính đang có giá trị con");
                }
                attributeDao.deleteAttribute(em, attribute);
                return null;
            });
        } catch (RuntimeException failure) {
            if (isConstraintViolation(failure)) {
                throw new BusinessException("Không thể xóa thuộc tính đang được sử dụng");
            }
            throw failure;
        }
    }

    public Long createValue(AttributeValueFormDTO form) {
        try {
            return TransactionUtil.execute(em -> {
                ProductAttributeEntity attribute = attributeDao.lockAttributeById(em, form.getAttributeId());
                if (attributeDao.existsValue(em, form.getAttributeId(), form.getValue())) {
                    throw duplicateValueError();
                }
                ProductAttributeValueEntity value = new ProductAttributeValueEntity(attribute, form.getValue());
                attributeDao.createValue(em, value);
                em.flush();
                return value.getId();
            });
        } catch (RuntimeException failure) {
            if (isConstraintViolation(failure)) {
                throw duplicateValueError();
            }
            throw failure;
        }
    }

    public void updateValue(Long valueId, AttributeValueFormDTO form) {
        try {
            TransactionUtil.execute(em -> {
                ProductAttributeEntity attribute = attributeDao.lockAttributeById(em, form.getAttributeId());
                ProductAttributeValueEntity value = attributeDao.requireValueById(em, valueId);
                if (!Objects.equals(value.getAttribute().getId(), attribute.getId())) {
                    throw new NotFoundException("Không tìm thấy giá trị thuộc tính");
                }
                if (!value.getValue().equalsIgnoreCase(form.getValue())
                        && attributeDao.existsValue(em, attribute.getId(), form.getValue())) {
                    throw duplicateValueError();
                }
                value.update(form.getValue());
                return null;
            });
        } catch (RuntimeException failure) {
            if (isConstraintViolation(failure)) {
                throw duplicateValueError();
            }
            throw failure;
        }
    }

    public Long deleteValue(Long valueId) {
        try {
            return TransactionUtil.execute(em -> {
                ProductAttributeValueEntity value = attributeDao.requireValueById(em, valueId);
                Long attributeId = value.getAttribute().getId();
                if (attributeDao.isValueUsedByVariant(em, valueId)) {
                    throw new BusinessException("Không thể xóa giá trị đang được biến thể sản phẩm sử dụng");
                }
                attributeDao.deleteValue(em, value);
                return attributeId;
            });
        } catch (RuntimeException failure) {
            if (isConstraintViolation(failure)) {
                throw new BusinessException("Không thể xóa giá trị đang được biến thể sản phẩm sử dụng");
            }
            throw failure;
        }
    }

    private static ValidationException duplicateNameError() {
        return new ValidationException(Map.of("name", "Tên thuộc tính đã tồn tại"));
    }

    private static ValidationException duplicateValueError() {
        return new ValidationException(Map.of("value", "Giá trị này đã tồn tại trong thuộc tính"));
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
