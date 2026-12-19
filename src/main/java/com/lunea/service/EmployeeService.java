package com.lunea.service;

import com.lunea.dao.UserDAO;
import com.lunea.dto.CustomerAdminDTO;
import com.lunea.dto.EmployeeDTO;
import com.lunea.dto.EmployeeFormDTO;
import com.lunea.dto.RoleDTO;
import com.lunea.entity.CustomerEntity;
import com.lunea.entity.EmployeeEntity;
import com.lunea.entity.RoleEntity;
import com.lunea.entity.UserEntity;
import com.lunea.entity.enums.EUserStatus;
import com.lunea.exception.BusinessException;
import com.lunea.exception.NotFoundException;
import com.lunea.exception.ValidationException;
import com.lunea.util.PasswordUtil;
import com.lunea.util.TransactionUtil;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.hibernate.exception.ConstraintViolationException;

public class EmployeeService {
    private static final Set<String> FIXED_ROLES = Set.of(
        RoleEntity.ADMIN, RoleEntity.SALES, RoleEntity.WAREHOUSE);

    private final UserDAO userDao = new UserDAO();

    public List<EmployeeDTO> listEmployees() {
        return TransactionUtil.execute(em -> userDao.findAllEmployees(em).stream()
            .map(EmployeeDTO::from)
            .toList());
    }

    public List<RoleDTO> listRoles() {
        return TransactionUtil.execute(em -> userDao.findAllRoles(em).stream()
            .filter(role -> FIXED_ROLES.contains(role.getName()))
            .map(RoleDTO::from)
            .toList());
    }

    public EmployeeDTO getEmployee(Long employeeId) {
        return TransactionUtil.execute(em -> {
            EmployeeEntity employee = userDao.findEmployeeWithRole(em, employeeId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy nhân viên"));
            return EmployeeDTO.from(employee);
        });
    }

    public Long createEmployee(EmployeeFormDTO form) {
        PasswordUtil.validateRawPassword("initialPassword", form.initialPassword());
        String normalizedEmail = UserEntity.normalizeEmail(form.email());
        String passwordHash = PasswordUtil.hash(form.initialPassword());

        try {
            return TransactionUtil.execute(em -> {
                if (userDao.existsByEmail(em, normalizedEmail)) {
                    throw new ValidationException(Map.of("email", "Email đã được sử dụng"));
                }
                RoleEntity role = requireFixedRole(em, form.roleId());
                EmployeeEntity employee = EmployeeEntity.create(
                    form.fullName(), normalizedEmail, passwordHash, form.phone(),
                    form.hireDate(), role);
                em.persist(employee);
                em.flush();
                return employee.getId();
            });
        } catch (RuntimeException failure) {
            if (isUniqueConstraintViolation(failure)) {
                throw new ValidationException(Map.of("email", "Email đã được sử dụng"));
            }
            throw failure;
        }
    }

    public void updateEmployee(Long employeeId, EmployeeFormDTO form) {
        TransactionUtil.execute(em -> {
            // 1. Khóa danh sách ADMIN active trước theo id tăng dần (chống race condition & deadlock)
            List<EmployeeEntity> activeAdmins = userDao.lockActiveAdmins(em);
            // 2. Tải nhân viên kèm role (404 nếu thiếu) và kiểm tra role thuộc 3 role cố định
            EmployeeEntity employee = userDao.findEmployeeWithRole(em, employeeId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy nhân viên"));
            RoleEntity role = requireFixedRole(em, form.roleId());

            // 3. Xác định trạng thái đích (kiểu enum EUserStatus; null thì giữ nguyên trạng thái cũ)
            EUserStatus nextStatus = form.status() == null ? employee.getStatus() : form.status();
            boolean wasActiveAdmin = isActiveAdmin(employee);
            // So sánh 2 giá trị enum EUserStatus để biết sau khi sửa còn là ADMIN hoạt động không
            boolean willBeActiveAdmin =
                RoleEntity.ADMIN.equals(role.getName()) && nextStatus == EUserStatus.ACTIVE;

            // 4. Chặn nếu thao tác này khóa hoặc hạ quyền ADMIN hoạt động cuối cùng
            ensureNotRemovingLastActiveAdmin(wasActiveAdmin, willBeActiveAdmin, activeAdmins.size());

            employee.updateInfo(form.fullName(), form.phone(), form.hireDate(), role);
            applyStatus(employee, nextStatus);
            return null;
        });
    }

    public void toggleEmployeeStatus(Long employeeId, EUserStatus nextStatus) {
        if (nextStatus == null) {
            throw new BusinessException("Trạng thái tài khoản không hợp lệ");
        }
        TransactionUtil.execute(em -> {
            // Khóa danh sách ADMIN active trước theo id tăng dần (chống race condition & deadlock)
            List<EmployeeEntity> activeAdmins = userDao.lockActiveAdmins(em);
            EmployeeEntity employee = userDao.findEmployeeWithRole(em, employeeId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy nhân viên"));

            boolean wasActiveAdmin = isActiveAdmin(employee);
            // So sánh 2 giá trị enum EUserStatus để biết sau khi sửa còn là ADMIN hoạt động không
            boolean willBeActiveAdmin =
                RoleEntity.ADMIN.equals(employee.getRole().getName())
                    && nextStatus == EUserStatus.ACTIVE;
            // Chặn nếu thao tác này khóa hoặc hạ quyền ADMIN hoạt động cuối cùng
            ensureNotRemovingLastActiveAdmin(wasActiveAdmin, willBeActiveAdmin, activeAdmins.size());
            applyStatus(employee, nextStatus);
            return null;
        });
    }

    public List<CustomerAdminDTO> listCustomers() {
        return TransactionUtil.execute(em -> userDao.findAllCustomers(em).stream()
            .map(CustomerAdminDTO::from)
            .toList());
    }

    public void toggleCustomerStatus(Long customerId, EUserStatus nextStatus) {
        if (nextStatus == null) {
            throw new BusinessException("Trạng thái tài khoản không hợp lệ");
        }
        TransactionUtil.execute(em -> {
            CustomerEntity customer = userDao.findCustomerById(em, customerId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy khách hàng"));
            applyStatus(customer, nextStatus);
            return null;
        });
    }

    public static void ensureNotRemovingLastActiveAdmin(
        boolean wasActiveAdmin, boolean willBeActiveAdmin, long activeAdminCount) {
        if (wasActiveAdmin && !willBeActiveAdmin && activeAdminCount <= 1) {
            throw new BusinessException("Không thể khóa hoặc hạ quyền ADMIN hoạt động cuối cùng");
        }
    }

    private RoleEntity requireFixedRole(EntityManager em, Long roleId) {
        RoleEntity role = userDao.findRoleById(em, roleId)
            .orElseThrow(() -> new ValidationException(Map.of("roleId", "Vai trò không tồn tại")));
        if (!FIXED_ROLES.contains(role.getName())) {
            throw new ValidationException(Map.of("roleId", "Vai trò không hợp lệ"));
        }
        return role;
    }

    private boolean isActiveAdmin(EmployeeEntity employee) {
        return employee.isActive() && RoleEntity.ADMIN.equals(employee.getRole().getName());
    }

    private void applyStatus(UserEntity user, EUserStatus nextStatus) {
        if (nextStatus == EUserStatus.LOCKED) {
            user.lock();
        } else {
            user.unlock();
        }
    }

    // Duyệt chuỗi nguyên nhân lỗi (getCause) vì Hibernate thường bọc ConstraintViolationException
    // bên trong PersistenceException/RollbackException khi DB chặn trùng UNIQUE(email)
    private boolean isUniqueConstraintViolation(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof ConstraintViolationException) {
                return true;
            }
        }
        return false;
    }
}
