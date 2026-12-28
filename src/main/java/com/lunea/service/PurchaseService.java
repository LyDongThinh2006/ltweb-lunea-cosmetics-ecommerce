package com.lunea.service;

import com.lunea.dao.InventoryDAO;
import com.lunea.dao.ProductVariantDAO;
import com.lunea.dao.PurchaseOrderDAO;
import com.lunea.dao.SupplierDAO;
import com.lunea.dto.PurchaseOrderDTO;
import com.lunea.dto.PurchaseOrderFormDTO;
import com.lunea.entity.EmployeeEntity;
import com.lunea.entity.PurchaseOrderEntity;
import com.lunea.entity.PurchaseOrderItemEntity;
import com.lunea.entity.SupplierEntity;
import com.lunea.exception.BusinessException;
import com.lunea.exception.ForbiddenException;
import com.lunea.exception.NotFoundException;
import com.lunea.util.TransactionUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import lombok.AllArgsConstructor;
import lombok.Getter;

public class PurchaseService {
    private static final DateTimeFormatter CODE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final PurchaseOrderDAO purchaseOrderDAO = new PurchaseOrderDAO();
    private final SupplierDAO supplierDAO = new SupplierDAO();
    private final ProductVariantDAO variantDAO = new ProductVariantDAO();
    private final InventoryDAO inventoryDAO = new InventoryDAO();

    public List<PurchaseOrderDTO> findAll() {
        return TransactionUtil.readSnapshot(em -> purchaseOrderDAO.findAllWithDetails(em)
                .stream()
                .map(PurchaseOrderDTO::fromSummary)
                .toList());
    }

    public List<PurchaseOrderDTO> findPage(int offset, int limit) {
        return TransactionUtil.readSnapshot(em -> purchaseOrderDAO.findPageWithDetails(em, offset, limit)
                .stream()
                .map(PurchaseOrderDTO::fromSummary)
                .toList());
    }

    public PurchaseOrderDTO getById(Long id) {
        return TransactionUtil.readSnapshot(em -> purchaseOrderDAO.findByIdWithDetails(em, id)
                .map(PurchaseOrderDTO::fromDetail)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy phiếu nhập hàng")));
    }

    public List<VariantOption> findVariantOptions() {
        return TransactionUtil.readSnapshot(em -> variantDAO.findAllWithProduct(em)
            .stream()
            .map(v -> new VariantOption(v.getId(), v.getSku(), v.getProduct().getName(), v.getVariantName()))
            .toList());
    }

    public Long createDraft(PurchaseOrderFormDTO form, Long employeeId) {
        if (employeeId == null) {
            throw new ForbiddenException();
        }
        return TransactionUtil.execute(em -> {
            SupplierEntity supplier = supplierDAO.requireById(em, form.getSupplierId());
            EmployeeEntity employee = em.find(EmployeeEntity.class, employeeId);
            if (employee == null) {
                throw new ForbiddenException();
            }
            String orderCode = generateUniqueCode(em);
            PurchaseOrderEntity po = PurchaseOrderEntity.create(orderCode, supplier, employee);
            addItems(em, po, form);
            em.persist(po);
            em.flush();
            return po.getId();
        });
    }

    public void updateDraft(long id, long version, PurchaseOrderFormDTO form) {
        TransactionUtil.execute(em -> {
            PurchaseOrderEntity purchase = purchaseOrderDAO.lockById(em, id)
                    .orElseThrow(() -> new NotFoundException("Không tìm thấy phiếu nhập hàng"));
            if (purchase.getVersion() != version) {
                throw new BusinessException("Phiếu nhập vừa được cập nhật, vui lòng tải lại trang");
            }
            SupplierEntity supplier = supplierDAO.requireById(em, form.getSupplierId());
            purchase.replaceDraft(supplier);
            em.lock(purchase, LockModeType.PESSIMISTIC_FORCE_INCREMENT);
            // Xóa dòng cũ trước khi ghi lại để cùng SKU vẫn thỏa ràng buộc duy nhất.
            em.flush();
            addItems(em, purchase, form);
            return null;
        });
    }

    private void addItems(EntityManager em, PurchaseOrderEntity purchase, PurchaseOrderFormDTO form) {
        for (PurchaseOrderFormDTO.ItemInput item : form.getItems()) {
            purchase.addItem(variantDAO.requireById(em, item.getVariantId()), item.getQuantity(), item.getUnitCost());
        }
    }

    public void placeOrder(Long id) {
        TransactionUtil.execute(em -> {
            PurchaseOrderEntity po = purchaseOrderDAO.lockById(em, id)
                    .orElseThrow(() -> new NotFoundException("Không tìm thấy phiếu nhập hàng"));
            po.markOrdered();
            return null;
        });
    }

    public void receive(Long id) {
        TransactionUtil.execute(em -> {
            PurchaseOrderEntity po = purchaseOrderDAO.lockById(em, id)
                    .orElseThrow(() -> new NotFoundException("Không tìm thấy phiếu nhập hàng"));
            po.markReceived();
            List<PurchaseOrderItemEntity> sortedItems = po.getItems().stream()
                    .sorted(Comparator.comparing(item -> item.getVariant().getId()))
                    .toList();
            for (PurchaseOrderItemEntity item : sortedItems) {
                inventoryDAO.increase(em, item.getVariant().getId(), item.getQuantity());
            }
            return null;
        });
    }

    public void cancel(Long id) {
        TransactionUtil.execute(em -> {
            PurchaseOrderEntity po = purchaseOrderDAO.lockById(em, id)
                    .orElseThrow(() -> new NotFoundException("Không tìm thấy phiếu nhập hàng"));
            po.cancel();
            return null;
        });
    }

    private String generateUniqueCode(EntityManager em) {
        for (int attempt = 0; attempt < 5; attempt++) {
            String candidate = "PO-" + LocalDateTime.now().format(CODE_TIME_FORMAT)
                    + "-" + ThreadLocalRandom.current().nextInt(100, 999);
            if (!purchaseOrderDAO.existsByOrderCode(em, candidate)) {
                return candidate;
            }
        }
        return "PO-" + System.currentTimeMillis();
    }

    @Getter
    @AllArgsConstructor
    public static final class VariantOption {
        private final Long id;
        private final String sku;
        private final String productName;
        private final String variantName;

        public String getLabel() {
            return sku + " — " + productName + " (" + variantName + ")";
        }
    }
}
