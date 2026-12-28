package com.lunea.config;

import com.lunea.entity.AddressEntity;
import com.lunea.entity.CartEntity;
import com.lunea.entity.CouponEntity;
import com.lunea.entity.CustomerEntity;
import com.lunea.entity.EmployeeEntity;
import com.lunea.entity.InventoryEntity;
import com.lunea.entity.OrderEntity;
import com.lunea.entity.PaymentEntity;
import com.lunea.entity.ProductVariantEntity;
import com.lunea.entity.PurchaseOrderEntity;
import com.lunea.entity.RegionEntity;
import com.lunea.entity.RoleEntity;
import com.lunea.entity.ShippingMethodEntity;
import com.lunea.entity.SupplierEntity;
import com.lunea.entity.enums.EDiscountType;
import com.lunea.entity.enums.EOrderStatus;
import com.lunea.entity.enums.EPaymentMethod;
import com.lunea.util.PasswordUtil;
import com.lunea.util.TransactionUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

final class DemoDataSeeder {
    private static final Logger LOG = LoggerFactory.getLogger(DemoDataSeeder.class);
    private static final List<Integer> MONTHLY_ORDERS = List.of(32, 43, 40, 49, 60, 76);
    private static final String ORDER_PREFIX = "LNDEMO-";
    private static final String EMAIL_DOMAIN = "@demo.lunea.example";
    private static final int CUSTOMER_COUNT = 30;
    private static final int RECEIVED_PURCHASES = 8;

    void run() {
        boolean seeded = TransactionUtil.execute(em -> {
            // Serialize demo imports across application instances using a role already seeded at startup.
            RoleEntity salesRole = em.createQuery("SELECT r FROM RoleEntity r WHERE r.name = :name", RoleEntity.class)
                .setParameter("name", RoleEntity.SALES).setLockMode(LockModeType.PESSIMISTIC_WRITE).getSingleResult();
            if (!em.createQuery("SELECT o.id FROM SalesOrder o WHERE o.orderCode = :code", Long.class)
                .setParameter("code", orderCode(1)).getResultList().isEmpty()) {
                return false;
            }

            String password = System.getenv("LUNEA_DEMO_PASSWORD");
            PasswordUtil.validateRawPassword("LUNEA_DEMO_PASSWORD", password);
            String demoHash = PasswordUtil.hash(password);
            String unusedHash = PasswordUtil.hash(UUID.randomUUID().toString());

            LocalDate cutoff = LocalDate.now().minusDays(4);
            YearMonth firstMonth = YearMonth.from(cutoff).minusMonths(MONTHLY_ORDERS.size() - 1L);
            LocalDate firstDay = firstMonth.atDay(1);
            RoleEntity warehouseRole = em.createQuery("SELECT r FROM RoleEntity r WHERE r.name = :name", RoleEntity.class)
                .setParameter("name", RoleEntity.WAREHOUSE).getSingleResult();
            EmployeeEntity sales = EmployeeEntity.create("Bán hàng Demo", "sales" + EMAIL_DOMAIN,
                demoHash, "0200000101", firstDay.minusMonths(1), salesRole);
            EmployeeEntity warehouse = EmployeeEntity.create("Nhân viên kho Demo", "warehouse" + EMAIL_DOMAIN,
                demoHash, "0200000102", firstDay.minusMonths(1), warehouseRole);
            em.persist(sales);
            em.persist(warehouse);

            List<AddressEntity> addresses = seedCustomers(em, demoHash, unusedHash, firstDay);
            List<ProductVariantEntity> variants = new DemoCatalog().seed(em);
            Map<ProductVariantEntity, Integer> reserved = seedOrders(em, cutoff, firstMonth, addresses, variants, sales);
            seedStock(em, firstDay, cutoff, warehouse, variants, reserved);
            return true;
        });
        LOG.info(seeded ? "Đã nạp dữ liệu nghiệp vụ LUNEA demo" : "Dữ liệu nghiệp vụ LUNEA demo đã tồn tại");
    }

    private List<AddressEntity> seedCustomers(EntityManager em, String demoHash, String unusedHash, LocalDate firstDay) {
        List<RegionEntity> wards = em.createQuery("""
            SELECT w FROM RegionEntity w WHERE w.level = 2 AND w.parent IS NOT NULL ORDER BY w.id
            """, RegionEntity.class).setMaxResults(6).getResultList();
        if (wards.isEmpty()) {
            throw new IllegalStateException("Dữ liệu demo cần ít nhất một phường/xã");
        }

        List<String> surnames = List.of("Nguyễn", "Trần", "Lê", "Phạm", "Hoàng", "Đỗ");
        List<String> givenNames = List.of("Minh Anh", "Thanh Hà", "Gia Linh", "Khánh An", "Bảo Ngọc");
        List<AddressEntity> addresses = new ArrayList<>(CUSTOMER_COUNT);
        for (int i = 0; i < CUSTOMER_COUNT; i++) {
            String name = surnames.get(i / givenNames.size()) + " " + givenNames.get(i % givenNames.size());
            String phone = String.format(Locale.ROOT, "020000%04d", i + 1);
            String email = String.format(Locale.ROOT, "khach%02d%s", i + 1, EMAIL_DOMAIN);
            CustomerEntity customer = CustomerEntity.create(name, email, i == 0 ? demoHash : unusedHash, phone,
                firstDay.minusDays(7 + i).atTime(9, 0));
            em.persist(customer);
            em.persist(new CartEntity(customer));
            AddressEntity address = AddressEntity.create(customer, name, phone, wards.get(i % wards.size()),
                (i + 10) + " Đường Demo LUNEA", true);
            em.persist(address);
            addresses.add(address);
        }
        return addresses;
    }

    private Map<ProductVariantEntity, Integer> seedOrders(
        EntityManager em, LocalDate cutoff, YearMonth firstMonth, List<AddressEntity> addresses,
        List<ProductVariantEntity> variants, EmployeeEntity sales
    ) {
        List<ShippingMethodEntity> shipping = em.createQuery("""
            SELECT s FROM ShippingMethodEntity s WHERE s.isActive = true ORDER BY s.id
            """, ShippingMethodEntity.class).setMaxResults(2).getResultList();
        if (shipping.isEmpty()) {
            throw new IllegalStateException("Dữ liệu demo cần ít nhất một phương thức vận chuyển đang hoạt động");
        }
        CouponEntity coupon = CouponEntity.create("LNDEMO10", EDiscountType.PERCENTAGE,
            BigDecimal.TEN, BigDecimal.ZERO, firstMonth.atDay(1).atStartOfDay(),
            cutoff.plusMonths(2).atTime(23, 59), 100, true);
        em.persist(coupon);

        var reserved = new HashMap<ProductVariantEntity, Integer>();
        var random = new Random(20261227L);
        int number = 0;
        for (int monthIndex = 0; monthIndex < MONTHLY_ORDERS.size(); monthIndex++) {
            YearMonth month = firstMonth.plusMonths(monthIndex);
            boolean latest = month.equals(YearMonth.from(cutoff));
            int days = latest ? cutoff.getDayOfMonth() : month.lengthOfMonth();
            int count = MONTHLY_ORDERS.get(monthIndex);
            for (int slot = 0; slot < count; slot++) {
                int customerIndex = latest && slot < 12 ? 0 : random.nextInt(addresses.size());
                AddressEntity address = addresses.get(customerIndex);
                LocalDateTime placedAt = month.atDay(1 + slot * days / count)
                    .atTime(9 + slot % 10, (slot * 13) % 60);
                Scenario scenario = scenario(latest, slot);
                int orderNumber = ++number;
                EPaymentMethod method = scenario.requiresTransfer || orderNumber % 4 == 0
                    ? EPaymentMethod.BANK_TRANSFER : EPaymentMethod.COD;
                EOrderStatus initial = method == EPaymentMethod.COD
                    ? EOrderStatus.WAITING_CONFIRMATION : EOrderStatus.WAITING_PAYMENT;
                OrderEntity order = OrderEntity.create(orderCode(orderNumber), address.getCustomer(), address,
                    shipping.get(orderNumber % shipping.size()), initial, "Đơn mẫu LUNEA", placedAt);

                addOrderItems(order, variants, random);
                if (orderNumber % 5 == 0) {
                    coupon.consumeUsage(order.getSubtotal(), placedAt);
                    order.applyCoupon(coupon);
                }
                em.persist(order);
                seedPayments(em, order, method, scenario, sales);
                if (order.getStatus() == EOrderStatus.CANCELED) {
                    if (order.getCoupon() != null) {
                        coupon.releaseUsage();
                    }
                } else {
                    for (var item : order.getItems()) {
                        reserved.merge(item.getVariant(), item.getQuantity(), Integer::sum);
                    }
                }
            }
        }
        return reserved;
    }

    private void addOrderItems(OrderEntity order, List<ProductVariantEntity> variants, Random random) {
        var selected = new HashSet<Integer>();
        int lines = 1 + random.nextInt(3);
        while (selected.size() < lines) {
            int index = random.nextInt(variants.size());
            if (selected.add(index)) {
                order.addItem(variants.get(index), 1 + random.nextInt(2));
            }
        }
    }

    private void seedPayments(EntityManager em, OrderEntity order, EPaymentMethod method,
                              Scenario scenario, EmployeeEntity sales) {
        BigDecimal amount = order.getFinalTotal();
        PaymentEntity payment = PaymentEntity.pending(order, method, amount);
        if (scenario == Scenario.FAILED || scenario == Scenario.RETRY) {
            payment.markFailed();
            em.persist(payment);
            if (scenario == Scenario.FAILED) {
                return;
            }
            payment = PaymentEntity.pending(order, method, amount);
        }
        em.persist(payment);
        if (scenario == Scenario.WAITING_PAYMENT) {
            return;
        }
        if (scenario == Scenario.CANCELED) {
            order.changeStatus(EOrderStatus.CANCELED, sales);
            payment.cancel();
            return;
        }

        if (method == EPaymentMethod.BANK_TRANSFER) {
            payment.complete(amount, "DEMO-BANK-" + order.getOrderCode(), order.getCreatedAt().plusMinutes(45));
            order.changeStatus(EOrderStatus.WAITING_CONFIRMATION, sales);
        }
        if (scenario == Scenario.REFUNDED) {
            order.changeStatus(EOrderStatus.CANCELED, sales);
            payment.confirmRefund(amount);
            return;
        }
        if (scenario == Scenario.WAITING_CONFIRMATION) {
            return;
        }

        order.changeStatus(EOrderStatus.PACKING, sales);
        if (scenario == Scenario.PACKING) {
            return;
        }
        order.changeStatus(EOrderStatus.SHIPPING, sales);
        if (scenario == Scenario.SHIPPING) {
            return;
        }
        if (method == EPaymentMethod.COD) {
            payment.complete(amount, null, order.getCreatedAt().plusDays(2));
        }
        order.changeStatus(EOrderStatus.COMPLETED, sales);
    }

    private void seedStock(EntityManager em, LocalDate firstDay, LocalDate cutoff, EmployeeEntity warehouse,
                           List<ProductVariantEntity> variants, Map<ProductVariantEntity, Integer> reserved) {
        List<SupplierEntity> suppliers = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            var supplier = SupplierEntity.create("Nhà cung cấp mẫu " + i, "020000020" + i,
                "supplier" + i + EMAIL_DOMAIN, "Kho mẫu LUNEA " + i);
            em.persist(supplier);
            suppliers.add(supplier);
        }

        for (int batch = 0; batch < RECEIVED_PURCHASES; batch++) {
            var receipt = PurchaseOrderEntity.create("LNDEMO-PN-" + (batch + 1),
                suppliers.get(batch % suppliers.size()), warehouse, firstDay.minusDays(8 - batch).atTime(8, 0));
            for (int index = batch; index < variants.size(); index += RECEIVED_PURCHASES) {
                ProductVariantEntity variant = variants.get(index);
                int soldOrReserved = reserved.getOrDefault(variant, 0);
                int remaining = index % 13 == 0 && soldOrReserved > 0 ? 0 : index % 9 == 0 ? 2 : 12 + index % 23;
                receipt.addItem(variant, soldOrReserved + remaining, unitCost(variant));
                em.persist(InventoryEntity.create(variant, remaining, 5));
            }
            receipt.markOrdered();
            receipt.markReceived();
            em.persist(receipt);
        }
        var draft = PurchaseOrderEntity.create("LNDEMO-PN-9", suppliers.get(0), warehouse, cutoff.atTime(9, 0));
        draft.addItem(variants.get(0), 20, unitCost(variants.get(0)));
        em.persist(draft);
        var ordered = PurchaseOrderEntity.create("LNDEMO-PN-10", suppliers.get(1), warehouse, cutoff.atTime(10, 0));
        ordered.addItem(variants.get(1), 15, unitCost(variants.get(1)));
        ordered.markOrdered();
        em.persist(ordered);
    }

    private BigDecimal unitCost(ProductVariantEntity variant) {
        return variant.getPrice().multiply(new BigDecimal("0.65"));
    }

    private static Scenario scenario(boolean latest, int slot) {
        if (!latest) {
            return switch (slot % 19) {
                case 0 -> Scenario.CANCELED;
                case 1 -> Scenario.REFUNDED;
                case 2 -> Scenario.RETRY;
                default -> Scenario.COMPLETED;
            };
        }
        return switch (slot % 12) {
            case 0 -> Scenario.WAITING_PAYMENT;
            case 1 -> Scenario.WAITING_CONFIRMATION;
            case 2 -> Scenario.PACKING;
            case 3 -> Scenario.SHIPPING;
            case 4 -> Scenario.FAILED;
            case 5 -> Scenario.CANCELED;
            case 6 -> Scenario.REFUNDED;
            case 7 -> Scenario.RETRY;
            default -> Scenario.COMPLETED;
        };
    }

    private static String orderCode(int number) {
        return ORDER_PREFIX + String.format(Locale.ROOT, "%03d", number);
    }

    private enum Scenario {
        WAITING_PAYMENT(true), WAITING_CONFIRMATION(false), PACKING(false), SHIPPING(false),
        FAILED(true), CANCELED(false), REFUNDED(true), RETRY(true), COMPLETED(false);

        private final boolean requiresTransfer;

        Scenario(boolean requiresTransfer) {
            this.requiresTransfer = requiresTransfer;
        }
    }
}
