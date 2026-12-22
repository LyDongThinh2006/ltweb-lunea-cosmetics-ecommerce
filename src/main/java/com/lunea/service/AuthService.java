package com.lunea.service;

import com.lunea.dao.UserDAO;
import com.lunea.dto.RegisterFormDTO;
import com.lunea.dto.SessionUserDTO;
import com.lunea.entity.CartEntity;
import com.lunea.entity.CustomerEntity;
import com.lunea.entity.EmployeeEntity;
import com.lunea.entity.UserEntity;
import com.lunea.exception.BusinessException;
import com.lunea.exception.ValidationException;
import com.lunea.util.PasswordUtil;
import com.lunea.util.TransactionUtil;
import org.hibernate.exception.ConstraintViolationException;

import java.util.Map;
import java.util.Optional;

public class AuthService {
    private final UserDAO userDao = new UserDAO();

    public SessionUserDTO register(RegisterFormDTO form) {
        PasswordUtil.validateRawPassword("password", form.getPassword());

        if (!form.getPassword().equals(form.getConfirmPassword())) {
            throw new ValidationException(Map.of("confirmPassword", "mật khẩu xác nhận không khớp"));
        }

        String normalizeEmail = UserEntity.normalizeEmail(form.getEmail());
        String passwordHash = PasswordUtil.hash(form.getPassword());

        try {
            return TransactionUtil.execute(em -> {
                if (userDao.existsByEmail(em, normalizeEmail)) {
                    throw new ValidationException(Map.of("email", "Email đã được sử dụng"));
                }
                CustomerEntity customer = CustomerEntity.create(
                    form.getFullName(), form.getEmail(), passwordHash, form.getPhone()
                );

                em.persist(customer);
                em.persist(new CartEntity(customer));
                em.flush();

                return toSessionUser(customer);
            });
        } catch (RuntimeException failure) {
            if (isUniqueConstraintViolation(failure)) {
                throw new ValidationException(Map.of("email", "Email đã được sử dụng"));
            }

            throw failure;
        }
    }

    public SessionUserDTO authenticate(String rawEmail, String rawPassword) {
        String normalizedEmail = UserEntity.normalizeEmail(rawEmail);
        return TransactionUtil.execute(em -> {
            UserEntity user = userDao.findByEmail(em, normalizedEmail)
                .orElseThrow(() -> new BusinessException("Email hoặc mật khẩu không đúng"));
            if (!PasswordUtil.matches(rawPassword, user.getPasswordHash())) {
                throw new BusinessException("Email hoặc mật khẩu không đúng");
            }
            if (!user.isActive()) {
                throw new BusinessException("Tài khoản đã bị khóa");
            }
            return toSessionUser(user);
        });
    }

    public Optional<SessionUserDTO> reload(Long userId) {
        if (userId == null) {
            return Optional.empty();
        }
        return TransactionUtil.execute(em -> userDao.findById(em, userId)
            .filter(UserEntity::isActive)
            .map(this::toSessionUser));
    }

    private SessionUserDTO toSessionUser(UserEntity user) {
        // Phải gọi trong transaction để đọc an toàn employee.getRole().getName() (FetchType.LAZY)
        if (user instanceof EmployeeEntity employee) {
            return new SessionUserDTO(employee.getId(), employee.getFullName(), "EMPLOYEE", employee.getRole().getName());
        }
        // Khách hàng không có vai trò nhân viên nên role = null
        return new SessionUserDTO(user.getId(), user.getFullName(), "CUSTOMER", null);
    }
    private boolean isUniqueConstraintViolation(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof ConstraintViolationException) {
                return true;
            }
        }
        return false;
    }
}
