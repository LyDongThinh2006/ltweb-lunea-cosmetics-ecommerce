package com.lunea.service;

import com.lunea.dao.UserDAO;
import com.lunea.dto.PasswordFormDTO;
import com.lunea.dto.ProfileDTO;
import com.lunea.dto.ProfileFormDTO;
import com.lunea.dto.SessionUserDTO;
import com.lunea.dto.SkinTypeOptionDTO;
import com.lunea.entity.CustomerEntity;
import com.lunea.entity.SkinTypeEntity;
import com.lunea.exception.ForbiddenException;
import com.lunea.exception.NotFoundException;
import com.lunea.exception.ValidationException;
import com.lunea.util.PasswordUtil;
import com.lunea.util.TransactionUtil;
import java.util.List;
import java.util.Map;

public class AccountService {
    private final UserDAO userDao = new UserDAO();

    public ProfileDTO getProfile(Long customerId) {
        return TransactionUtil.execute(em -> {
            CustomerEntity customer = requireActiveCustomer(em, customerId);
            return ProfileDTO.from(customer);
        });
    }

    public List<SkinTypeOptionDTO> listSkinTypes() {
        return TransactionUtil.execute(em -> userDao.findAllSkinTypes(em).stream()
            .map(SkinTypeOptionDTO::from)
            .toList());
    }

    public SessionUserDTO updateProfile(Long customerId, ProfileFormDTO form) {
        return TransactionUtil.execute(em -> {
            CustomerEntity customer = requireActiveCustomer(em, customerId);
            SkinTypeEntity skinType = null;
            if (form.skinTypeId() != null) {
                skinType = em.find(SkinTypeEntity.class, form.skinTypeId());
                if (skinType == null) {
                    throw new ValidationException(Map.of("skinTypeId", "Loại da không tồn tại"));
                }
            }
            customer.updateProfile(form.fullName(), form.phone(), form.dateOfBirth(), form.gender(), skinType);
            return new SessionUserDTO(customer.getId(), customer.getFullName(), "CUSTOMER", null);
        });
    }

    public void changePassword(Long customerId, PasswordFormDTO form) {
        PasswordUtil.validateRawPassword("newPassword", form.newPassword());
        if (!form.newPassword().equals(form.confirmPassword())) {
            throw new ValidationException(Map.of("confirmPassword", "Mật khẩu xác nhận không khớp"));
        }

        String currentHash = TransactionUtil.execute(em ->
            requireActiveCustomer(em, customerId).getPasswordHash());

        if (!PasswordUtil.matches(form.currentPassword(), currentHash)) {
            throw new ValidationException(Map.of("currentPassword", "Mật khẩu hiện tại không đúng"));
        }
        String newPasswordHash = PasswordUtil.hash(form.newPassword());

        TransactionUtil.execute(em -> {
            CustomerEntity customer = requireActiveCustomer(em, customerId);
            if (!currentHash.equals(customer.getPasswordHash())) {
                throw new ValidationException(Map.of("currentPassword", "Mật khẩu hiện tại không đúng"));
            }
            customer.changePasswordHash(newPasswordHash);
            return null;
        });
    }

    private CustomerEntity requireActiveCustomer(jakarta.persistence.EntityManager em, Long customerId) {
        CustomerEntity customer = userDao.findCustomerWithSkinType(em, customerId)
            .orElseThrow(() -> new NotFoundException("Không tìm thấy tài khoản khách hàng"));
        if (!customer.isActive()) {
            throw new ForbiddenException();
        }
        return customer;
    }
}
