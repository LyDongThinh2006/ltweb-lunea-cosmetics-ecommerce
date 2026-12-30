package com.lunea.service;

import com.lunea.config.VnpayConfig;
import com.lunea.dto.VnpayCallbackResultDTO;
import com.lunea.entity.AddressEntity;
import com.lunea.entity.BrandEntity;
import com.lunea.entity.CategoryEntity;
import com.lunea.entity.CustomerEntity;
import com.lunea.entity.OrderEntity;
import com.lunea.entity.PaymentEntity;
import com.lunea.entity.ProductEntity;
import com.lunea.entity.ProductVariantEntity;
import com.lunea.entity.RegionEntity;
import com.lunea.entity.ShippingMethodEntity;
import com.lunea.entity.enums.EOrderStatus;
import com.lunea.entity.enums.EPaymentMethod;
import com.lunea.entity.enums.EPaymentStatus;
import com.lunea.entity.enums.EProductStatus;
import com.lunea.exception.BusinessException;
import com.lunea.util.VnpayUtil;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VnpayServiceTest {
    private static final String SECRET = "TEST_VNPAY_SECRET_KEY_2026";
    private final VnpayService service = new VnpayService();

    @Test
    void processCallbackRejectsBadSignatureTmnCodeTxnRefAndAmount() throws Exception {
        VnpayConfig config = config();
        assertEquals("97", service.processCallback(Map.of("vnp_TmnCode", "TMN001"), config).getRspCode());

        Map<String, String> wrongTmn = signedParams("OTHER_TMN", "LN01-1", "23000000", "00", "00", "14001");
        assertEquals("97", service.processCallback(wrongTmn, config).getRspCode());

        Map<String, String> badRef = signedParams("TMN001", "INVALIDREF", "23000000", "00", "00", "14001");
        assertEquals("01", service.processCallback(badRef, config).getRspCode());

        Map<String, String> badAmount = signedParams("TMN001", "LN01-1", "0", "00", "00", "14001");
        assertEquals("04", service.processCallback(badAmount, config).getRspCode());
    }

    @Test
    void applyCallbackCompletesOrderIdempotentlyAndHandlesFailureAndAmountMismatch() throws Exception {
        OrderEntity order = createOrder(10L, "LNTEST10", EOrderStatus.WAITING_PAYMENT);
        PaymentEntity payment = createPayment(55L, order, EPaymentMethod.VNPAY);
        var txnRef = VnpayUtil.parseTxnRef("LNTEST10-55").orElseThrow();
        AtomicInteger flushes = new AtomicInteger();

        // Sai số tiền -> trả 04 và giữ nguyên trạng thái PENDING
        VnpayCallbackResultDTO wrongAmount = service.applyCallback(order, List.of(payment), txnRef,
                order.getFinalTotal().add(BigDecimal.ONE),
                Map.of("vnp_ResponseCode", "00", "vnp_TransactionStatus", "00", "vnp_TransactionNo", "99999"),
                flushes::incrementAndGet);
        assertEquals("04", wrongAmount.getRspCode());
        assertFalse(wrongAmount.isSucceeded());
        assertEquals(EPaymentStatus.PENDING, payment.getStatus());
        assertEquals(0, flushes.get());

        // Thành công -> Payment COMPLETED, Order WAITING_CONFIRMATION
        VnpayCallbackResultDTO ok = service.applyCallback(order, List.of(payment), txnRef, order.getFinalTotal(),
                Map.of("vnp_ResponseCode", "00", "vnp_TransactionStatus", "00",
                        "vnp_TransactionNo", "14888999", "vnp_PayDate", "20261230174000"),
                flushes::incrementAndGet);
        assertEquals("00", ok.getRspCode());
        assertTrue(ok.isSucceeded());
        assertEquals(EPaymentStatus.COMPLETED, payment.getStatus());
        assertEquals("VNPAY-14888999", payment.getTransactionCode());
        assertEquals(LocalDateTime.of(2026, 12, 30, 17, 40, 0), payment.getPaidAt());
        assertEquals(EOrderStatus.WAITING_CONFIRMATION, order.getStatus());
        assertEquals(1, flushes.get());

        // Gọi lại lần 2 (ví dụ ReturnURL sau IPN) -> trả 02 nhưng vẫn báo thành công cho người dùng
        VnpayCallbackResultDTO repeat = service.applyCallback(order, List.of(payment), txnRef, order.getFinalTotal(),
                Map.of("vnp_ResponseCode", "00", "vnp_TransactionStatus", "00", "vnp_TransactionNo", "14888999"),
                flushes::incrementAndGet);
        assertEquals("02", repeat.getRspCode());
        assertTrue(repeat.isSucceeded());
        assertEquals(1, flushes.get());
    }

    @Test
    void applyCallbackMarksFailedOnCancelAndProtectsAgainstStaleCallbackAfterRetry() throws Exception {
        OrderEntity order = createOrder(11L, "LNTEST11", EOrderStatus.WAITING_PAYMENT);
        PaymentEntity attempt1 = createPayment(60L, order, EPaymentMethod.VNPAY);
        var ref1 = VnpayUtil.parseTxnRef("LNTEST11-60").orElseThrow();

        // Khách bấm hủy trên VNPAY (mã 24) -> FAILED, đơn giữ nguyên WAITING_PAYMENT
        VnpayCallbackResultDTO canceledOnGateway = service.applyCallback(order, List.of(attempt1), ref1,
                order.getFinalTotal(), Map.of("vnp_ResponseCode", "24", "vnp_TransactionStatus", "02"), () -> { });
        assertEquals("00", canceledOnGateway.getRspCode());
        assertFalse(canceledOnGateway.isSucceeded());
        assertEquals(EPaymentStatus.FAILED, attempt1.getStatus());
        assertEquals(EOrderStatus.WAITING_PAYMENT, order.getStatus());

        // Tạo lần thử mới từ PENDING bị bỏ dở -> đánh dấu lần cũ FAILED và tạo lần mới PENDING
        PaymentEntity attempt2 = service.prepareRetryAttempt(order, List.of(attempt1));
        setId(attempt2, 61L);
        assertEquals(EPaymentStatus.PENDING, attempt2.getStatus());

        PaymentEntity attempt3 = service.prepareRetryAttempt(order, List.of(attempt1, attempt2));
        setId(attempt3, 62L);
        assertEquals(EPaymentStatus.FAILED, attempt2.getStatus());
        assertEquals(EPaymentStatus.PENDING, attempt3.getStatus());

        // Lần 3 thành công
        var ref3 = VnpayUtil.parseTxnRef("LNTEST11-62").orElseThrow();
        VnpayCallbackResultDTO paid3 = service.applyCallback(order, List.of(attempt1, attempt2, attempt3), ref3,
                order.getFinalTotal(),
                Map.of("vnp_ResponseCode", "00", "vnp_TransactionStatus", "00", "vnp_TransactionNo", "777001"),
                () -> { });
        assertEquals("00", paid3.getRspCode());
        assertTrue(paid3.isSucceeded());

        // Lần 2 cũ bất ngờ gửi callback sau -> trả 02, không ghi đè
        var ref2 = VnpayUtil.parseTxnRef("LNTEST11-61").orElseThrow();
        VnpayCallbackResultDTO stale = service.applyCallback(order, List.of(attempt1, attempt2, attempt3), ref2,
                order.getFinalTotal(),
                Map.of("vnp_ResponseCode", "00", "vnp_TransactionStatus", "00", "vnp_TransactionNo", "777002"),
                () -> { });
        assertEquals("02", stale.getRspCode());
        assertEquals(EPaymentStatus.FAILED, attempt2.getStatus());
        assertEquals(EPaymentStatus.COMPLETED, attempt3.getStatus());
        assertThrows(BusinessException.class,
                () -> service.prepareRetryAttempt(order, List.of(attempt1, attempt2, attempt3)));
    }

    @Test
    void applyCallbackDoesNotResurrectCanceledOrder() throws Exception {
        OrderEntity order = createOrder(12L, "LNTEST12", EOrderStatus.WAITING_PAYMENT);
        PaymentEntity payment = createPayment(70L, order, EPaymentMethod.VNPAY);
        order.changeStatus(EOrderStatus.CANCELED, null);
        payment.cancel();

        var ref = VnpayUtil.parseTxnRef("LNTEST12-70").orElseThrow();
        VnpayCallbackResultDTO result = service.applyCallback(order, List.of(payment), ref, order.getFinalTotal(),
                Map.of("vnp_ResponseCode", "00", "vnp_TransactionStatus", "00", "vnp_TransactionNo", "888001"),
                () -> { });
        assertEquals("02", result.getRspCode());
        assertFalse(result.isSucceeded());
        assertEquals(EOrderStatus.CANCELED, order.getStatus());
        assertEquals(EPaymentStatus.CANCELED, payment.getStatus());
    }

    private static Map<String, String> signedParams(String tmnCode, String txnRef, String amount,
                                                    String responseCode, String txStatus, String txNo) {
        Map<String, String> sorted = new TreeMap<>();
        sorted.put("vnp_TmnCode", tmnCode);
        sorted.put("vnp_TxnRef", txnRef);
        sorted.put("vnp_Amount", amount);
        sorted.put("vnp_ResponseCode", responseCode);
        sorted.put("vnp_TransactionStatus", txStatus);
        sorted.put("vnp_TransactionNo", txNo);
        StringBuilder hashData = new StringBuilder();
        for (Map.Entry<String, String> entry : sorted.entrySet()) {
            if (!hashData.isEmpty()) hashData.append('&');
            hashData.append(entry.getKey()).append('=').append(entry.getValue());
        }
        Map<String, String> result = new LinkedHashMap<>(sorted);
        result.put("vnp_SecureHash", VnpayUtil.hmacSha512(SECRET, hashData.toString()));
        return result;
    }

    private static VnpayConfig config() throws Exception {
        var method = VnpayConfig.class.getDeclaredMethod("configured", java.util.function.UnaryOperator.class);
        method.setAccessible(true);
        @SuppressWarnings("unchecked")
        var optional = (java.util.Optional<VnpayConfig>) method.invoke(null,
                (java.util.function.UnaryOperator<String>) Map.of(
                        "LUNEA_VNPAY_TMN_CODE", "TMN001",
                        "LUNEA_VNPAY_HASH_SECRET", SECRET)::get);
        return optional.orElseThrow();
    }

    private static OrderEntity createOrder(long id, String code, EOrderStatus status) throws Exception {
        var customer = CustomerEntity.create("Khách thử", "vnpay@example.test", "hash", "0901234567");
        var province = new RegionEntity("TP. Hồ Chí Minh", 1, null);
        var ward = new RegionEntity("Phường Bến Nghé", 2, province);
        var address = AddressEntity.create(customer, "Người nhận", "0901234567", ward, "123 Lê Lợi", true);
        var shipping = ShippingMethodEntity.create("Tiêu chuẩn", new BigDecimal("30000"), 3, true);
        var order = OrderEntity.create(code, customer, address, shipping, status, null);
        var brand = new BrandEntity("LUNEA", null, null, null);
        var category = new CategoryEntity("Dưỡng da", "duong-da", null, null);
        var product = new ProductEntity("Serum", "serum", brand, category,
                null, null, null, EProductStatus.ACTIVE);
        order.addItem(new ProductVariantEntity(product, "SR-30", "30ml", new BigDecimal("200000")), 1);
        setId(order, id);
        return order;
    }

    private static PaymentEntity createPayment(long id, OrderEntity order, EPaymentMethod method) throws Exception {
        PaymentEntity payment = PaymentEntity.pending(order, method, order.getFinalTotal());
        setId(payment, id);
        return payment;
    }

    private static void setId(Object entity, long id) throws Exception {
        Field field = entity.getClass().getDeclaredField("id");
        field.setAccessible(true);
        field.set(entity, id);
    }
}
