package com.lunea.service;

import com.lunea.dao.CouponDAO;
import com.lunea.dao.InventoryDAO;
import com.lunea.dao.OrderDAO;
import com.lunea.dao.PaymentDAO;
import com.lunea.dto.AdminOrderDetailDTO;
import com.lunea.dto.AdminOrderRowDTO;
import com.lunea.dto.ConfirmBankTransferFormDTO;
import com.lunea.dto.ConfirmRefundFormDTO;
import com.lunea.dto.OrderDetailDTO;
import com.lunea.dto.OrderSummaryDTO;
import com.lunea.entity.EmployeeEntity;
import com.lunea.entity.OrderEntity;
import com.lunea.entity.OrderItemEntity;
import com.lunea.entity.RoleEntity;
import com.lunea.entity.enums.EOrderStatus;
import com.lunea.entity.enums.EPaymentMethod;
import com.lunea.entity.enums.EPaymentStatus;
import com.lunea.exception.BusinessException;
import com.lunea.exception.ForbiddenException;
import com.lunea.exception.NotFoundException;
import com.lunea.util.TransactionUtil;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

public class OrderService {
    private final OrderDAO orderDao = new OrderDAO();
    private final InventoryDAO inventoryDao = new InventoryDAO();
    private final CouponDAO couponDao = new CouponDAO();
    private final PaymentDAO paymentDao = new PaymentDAO();
    private final PaymentService paymentService = new PaymentService();

    public List<OrderSummaryDTO> listCustomerOrders(long customerId, int offset, int limit) {
        return orderDao.findCustomerOrders(customerId, offset, limit);
    }

    public OrderDetailDTO customerOrder(long customerId, long orderId) {
        return orderDao.findCustomerOrder(customerId, orderId).orElseThrow(NotFoundException::new);
    }

    public List<AdminOrderRowDTO> listAdminOrders(EOrderStatus status, int offset, int limit) {
        return orderDao.findAdminOrders(status, offset, limit);
    }

    public AdminOrderDetailDTO adminOrder(long orderId) {
        return orderDao.findAdminOrder(orderId).orElseThrow(NotFoundException::new);
    }

    public void advancePreparation(long employeeId, long orderId, EOrderStatus next) {
        TransactionUtil.execute(em -> {
            var employee = requireSalesEmployee(em, employeeId);
            var order = orderDao.lockById(em, orderId).orElseThrow(NotFoundException::new);
            if (next == null || next != order.getStatus().nextPreparationStatus()) {
                throw new BusinessException("Đơn hàng không thể chuyển sang trạng thái đã chọn");
            }
            if (next == EOrderStatus.PACKING && paymentDao.findByOrder(em, orderId).stream()
                    .noneMatch(payment -> payment.getStatus().permitsPacking(payment.getMethod()))) {
                throw new BusinessException("Cần xác nhận thanh toán trước khi đóng gói đơn hàng");
            }
            order.changeStatus(next, employee);
            return null;
        });
    }

    public void completeCod(long employeeId, long orderId, BigDecimal receivedAmount) {
        TransactionUtil.execute(em -> {
            var employee = requireSalesEmployee(em, employeeId);
            var order = orderDao.lockById(em, orderId).orElseThrow(NotFoundException::new);
            if (!order.getStatus().canMoveTo(EOrderStatus.COMPLETED)) {
                throw new BusinessException("Chỉ hoàn tất COD khi đơn đang giao");
            }

            paymentService.completeCod(em, order, receivedAmount);
            order.changeStatus(EOrderStatus.COMPLETED, employee);
            return null;
        });
    }

    public void confirmBankTransfer(long employeeId, ConfirmBankTransferFormDTO form) {
        TransactionUtil.execute(em -> {
            var employee = requireSalesEmployee(em, employeeId);
            var order = orderDao.lockById(em, form.getOrderId()).orElseThrow(NotFoundException::new);
            paymentService.confirmBankTransfer(em, order, form);
            order.changeStatus(EOrderStatus.WAITING_CONFIRMATION, employee);
            return null;
        });
    }

    public void failBankTransfer(long employeeId, long orderId, long paymentId) {
        TransactionUtil.execute(em -> {
            requireSalesEmployee(em, employeeId);
            var order = orderDao.lockById(em, orderId).orElseThrow(NotFoundException::new);
            paymentService.failBankTransfer(em, order, paymentId);
            return null;
        });
    }

    public void confirmRefund(long employeeId, ConfirmRefundFormDTO form) {
        TransactionUtil.execute(em -> {
            requireSalesEmployee(em, employeeId);
            var order = orderDao.lockById(em, form.getOrderId()).orElseThrow(NotFoundException::new);
            paymentService.confirmRefund(em, order, form.getPaymentId(), form.refundedAmountValue());
            return null;
        });
    }

    public void retryBankTransfer(long customerId, long orderId) {
        TransactionUtil.execute(em -> {
            var order = orderDao.lockByCustomer(em, customerId, orderId).orElseThrow(NotFoundException::new);
            if (!order.getCustomer().isActive()) {
                throw new ForbiddenException();
            }
            paymentService.retryBankTransfer(em, order);
            return null;
        });
    }

    public void completePaidBankOrder(long employeeId, long orderId) {
        TransactionUtil.execute(em -> {
            var employee = requireSalesEmployee(em, employeeId);
            var order = orderDao.lockById(em, orderId).orElseThrow(NotFoundException::new);
            if (!order.getStatus().canMoveTo(EOrderStatus.COMPLETED)
                    || paymentDao.findByOrder(em, orderId).stream().noneMatch(payment ->
                            payment.getMethod() == EPaymentMethod.BANK_TRANSFER
                                    && payment.getStatus() == EPaymentStatus.COMPLETED)) {
                throw new BusinessException("Chỉ hoàn tất đơn đang giao có chuyển khoản đã xác nhận");
            }
            order.changeStatus(EOrderStatus.COMPLETED, employee);
            return null;
        });
    }

    public void cancelByCustomer(long customerId, long orderId) {
        TransactionUtil.execute(em -> {
            var order = orderDao.lockByCustomer(em, customerId, orderId).orElseThrow(NotFoundException::new);
            if (!order.getCustomer().isActive()) {
                throw new ForbiddenException();
            }
            cancelLockedOrder(em, order, null);
            return null;
        });
    }

    public void cancelByStaff(long employeeId, long orderId) {
        TransactionUtil.execute(em -> {
            var employee = requireSalesEmployee(em, employeeId);
            var order = orderDao.lockById(em, orderId).orElseThrow(NotFoundException::new);
            cancelLockedOrder(em, order, employee);
            return null;
        });
    }

    private EmployeeEntity requireSalesEmployee(EntityManager em, long employeeId) {
        var employee = em.find(EmployeeEntity.class, employeeId);
        if (employee == null || !employee.isActive()) {
            throw new ForbiddenException();
        }
        String role = employee.getRole().getName();
        if (!RoleEntity.SALES.equals(role) && !RoleEntity.ADMIN.equals(role)) {
            throw new ForbiddenException();
        }
        return employee;
    }

    private void cancelLockedOrder(EntityManager em, OrderEntity order, EmployeeEntity employee) {
        EOrderStatus status = order.getStatus();
        boolean canCancel = employee == null ? status.canCancelByCustomer() : status.canMoveTo(EOrderStatus.CANCELED);
        if (!canCancel) {
            throw new BusinessException("Đơn hàng không thể hủy ở trạng thái hiện tại");
        }

        order.getItems().stream()
                .sorted(Comparator.comparingLong((OrderItemEntity item) -> item.getVariant().getId()))
                .forEach(item -> inventoryDao.increase(em, item.getVariant().getId(), item.getQuantity()));
        if (order.getCoupon() != null) {
            couponDao.release(em, order.getCoupon().getId());
        }
        order.changeStatus(EOrderStatus.CANCELED, employee);
        for (var payment : paymentDao.findByOrder(em, order.getId())) {
            if (payment.getStatus() == EPaymentStatus.PENDING) {
                payment.cancel();
            }
        }
    }
}
