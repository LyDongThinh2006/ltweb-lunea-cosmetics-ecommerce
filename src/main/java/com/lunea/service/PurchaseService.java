package com.lunea.service;

import com.lunea.dao.InventoryDAO;
import com.lunea.dao.ProductVariantDAO;
import com.lunea.dao.PurchaseOrderDAO;
import com.lunea.dao.SupplierDAO;
import com.lunea.dto.PurchaseOrderDTO;
import com.lunea.dto.PurchaseOrderFormDTO;
import com.lunea.entity.EmployeeEntity;
import com.lunea.entity.ProductVariantEntity;
import com.lunea.entity.PurchaseOrderEntity;
import com.lunea.entity.PurchaseOrderItemEntity;
import com.lunea.entity.SupplierEntity;
import com.lunea.exception.ForbiddenException;
import com.lunea.exception.NotFoundException;
import com.lunea.util.TransactionUtil;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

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

    public PurchaseOrderDTO getById(Long id) {
        return TransactionUtil.readSnapshot(em -> purchaseOrderDAO.findByIdWithDetails(em, id)
                .map(PurchaseOrderDTO::fromDetail)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy phiếu nhập hàng")));
    }

    public List<VariantOption> findVariantOptions() {
        return TransactionUtil.readSnapshot(em -> em.createQuery(
                "SELECT v FROM ProductVariantEntity v JOIN FETCH v.product p ORDER BY p.name ASC, v.sku ASC",
                ProductVariantEntity.class)
            .getResultList()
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
            for (PurchaseOrderFormDTO.ItemInput item : form.getItems()) {
                ProductVariantEntity variant = variantDAO.requireById(em, item.getVariantId());
                po.addItem(variant, item.getQuantity(), item.getUnitCost());
            }
            em.persist(po);
            em.flush();
            return po.getId();
        });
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

    private String generateUniqueCode(jakarta.persistence.EntityManager em) {
        for (int attempt = 0; attempt < 5; attempt++) {
            String candidate = "PO-" + LocalDateTime.now().format(CODE_TIME_FORMAT)
                    + "-" + ThreadLocalRandom.current().nextInt(100, 999);
            if (!purchaseOrderDAO.existsByOrderCode(em, candidate)) {
                return candidate;
            }
        }
        return "PO-" + System.currentTimeMillis();
    }

    public record VariantOption(Long id, String sku, String productName, String variantName) {
        public String getLabel() {
            return sku + " — " + productName + " (" + variantName + ")";
        }
    }
}
