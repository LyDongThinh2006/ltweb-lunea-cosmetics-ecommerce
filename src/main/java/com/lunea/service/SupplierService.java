package com.lunea.service;

import com.lunea.dao.SupplierDAO;
import com.lunea.dto.SupplierDTO;
import com.lunea.dto.SupplierFormDTO;
import com.lunea.entity.SupplierEntity;
import com.lunea.exception.BusinessException;
import com.lunea.exception.ValidationException;
import com.lunea.util.TransactionUtil;
import java.util.List;
import java.util.Map;

public class SupplierService {
    private final SupplierDAO supplierDAO = new SupplierDAO();

    public List<SupplierDTO> findAll() {
        return findPage(0, Integer.MAX_VALUE);
    }

    public List<SupplierDTO> findPage(int offset, int limit) {
        return TransactionUtil.readSnapshot(em -> supplierDAO.findPage(em, offset, limit)
                .stream()
                .map(SupplierDTO::from)
                .toList());
    }

    public SupplierDTO getById(Long id) {
        return TransactionUtil.readSnapshot(em -> SupplierDTO.from(supplierDAO.requireById(em, id)));
    }

    public Long create(SupplierFormDTO form) {
        return TransactionUtil.execute(em -> {
            if (supplierDAO.existsByName(em, form.getName(), null)) {
                throw new ValidationException(Map.of("name", "Tên nhà cung cấp đã tồn tại"));
            }
            SupplierEntity supplier = SupplierEntity.create(
                    form.getName(), form.getPhone(), form.getEmail(), form.getAddress());
            supplierDAO.create(em, supplier);
            em.flush();
            return supplier.getId();
        });
    }

    public void update(Long id, SupplierFormDTO form) {
        TransactionUtil.execute(em -> {
            SupplierEntity supplier = supplierDAO.requireById(em, id);
            if (supplierDAO.existsByName(em, form.getName(), id)) {
                throw new ValidationException(Map.of("name", "Tên nhà cung cấp đã tồn tại"));
            }
            supplier.update(form.getName(), form.getPhone(), form.getEmail(), form.getAddress());
            return null;
        });
    }

    public void delete(Long id) {
        TransactionUtil.execute(em -> {
            SupplierEntity supplier = supplierDAO.requireById(em, id);
            if (supplierDAO.hasPurchaseOrders(em, id)) {
                throw new BusinessException("Không thể xóa nhà cung cấp đã có phiếu nhập hàng");
            }
            supplierDAO.delete(em, supplier);
            return null;
        });
    }
}
