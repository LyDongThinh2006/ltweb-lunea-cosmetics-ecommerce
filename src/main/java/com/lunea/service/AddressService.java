package com.lunea.service;

import com.lunea.dao.AddressDAO;
import com.lunea.dao.OrderDAO;
import com.lunea.dao.RegionDAO;
import com.lunea.dao.UserDAO;
import com.lunea.dto.AddressDTO;
import com.lunea.dto.AddressFormDTO;
import com.lunea.dto.RegionDTO;
import com.lunea.entity.AddressEntity;
import com.lunea.entity.CustomerEntity;
import com.lunea.entity.RegionEntity;
import com.lunea.exception.ForbiddenException;
import com.lunea.exception.NotFoundException;
import com.lunea.exception.ValidationException;
import com.lunea.util.TransactionUtil;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Map;
import java.util.function.BiPredicate;

public class AddressService {
    private final AddressDAO addressDao = new AddressDAO();
    private final RegionDAO regionDao = new RegionDAO();
    private final UserDAO userDao = new UserDAO();

    private final BiPredicate<EntityManager, Long> referencedChecker;

    public AddressService() {
        this(new OrderDAO()::existsByShippingAddressId);
    }

    public AddressService(BiPredicate<EntityManager, Long> referencedChecker) {
        this.referencedChecker = referencedChecker;
    }

    public List<AddressDTO> list(long customerId) {
        return TransactionUtil.execute(em -> addressDao.findActiveByCustomer(em, customerId)
            .stream()
            .map(AddressDTO::from)
            .toList());
    }

    public AddressDTO getOwnedForEdit(Long customerId, Long addressId) {
        return TransactionUtil.execute(em -> {
            AddressEntity address = addressDao.findOwned(em, addressId, customerId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy địa chỉ"));
            return AddressDTO.from(address);
        });
    }

    public List<RegionDTO> listProvinces() {
        return TransactionUtil.execute(em -> regionDao.findRoots(em).stream()
            .map(RegionDTO::from)
            .toList());
    }

    public List<RegionDTO> listChildRegions(Long parentId) {
        return TransactionUtil.execute(em -> regionDao.findByParent(em, parentId)
            .stream()
            .map(RegionDTO::from)
            .toList());
    }

    public Long create(Long customerId, AddressFormDTO form) {
        return create(customerId, form, null);
    }

    public Long create(Long customerId, AddressFormDTO form, Long provinceId) {
        return TransactionUtil.execute(em -> {
            CustomerEntity customer = userDao.lockActiveCustomer(em, customerId)
                .orElseThrow(ForbiddenException::new);
            RegionEntity ward = requireLeafRegion(em, form.wardId(), provinceId);

            boolean makeDefault = form.isDefault() || addressDao.countActiveByCustomer(em, customerId) == 0;
            if (makeDefault) {
                addressDao.clearDefaultForCustomer(em, customerId);
            }
            AddressEntity address = AddressEntity.create(customer, form.receiverName(), form.receiverPhone(),
                ward, form.street(), makeDefault);
            em.persist(address);
            em.flush();
            return address.getId();
        });
    }

    public Long update(Long customerId, Long addressId, AddressFormDTO form) {
        return update(customerId, addressId, form, null);
    }

    public Long update(Long customerId, Long addressId, AddressFormDTO form, Long provinceId) {
        return TransactionUtil.execute(em -> {
            CustomerEntity customer = userDao.lockActiveCustomer(em, customerId)
                .orElseThrow(ForbiddenException::new);
            AddressEntity existing = addressDao.findOwned(em, addressId, customerId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy địa chỉ"));

            RegionEntity ward = requireLeafRegion(em, form.wardId(), provinceId);

            boolean wasDefault = existing.isDefault();
            boolean makeDefault = resolveDefaultOnUpdate(wasDefault, form.isDefault());
            if (makeDefault && !wasDefault) {
                addressDao.clearDefaultForCustomer(em, customerId);
            }

            if (referencedChecker.test(em, existing.getId())) {
                existing.archive();

                AddressEntity replacement = AddressEntity.create(
                    customer, form.receiverName(), form.receiverPhone(), ward, form.street(), makeDefault
                );
                em.persist(replacement);
                em.flush();
                return replacement.getId();
            }

            existing.update(form.receiverName(), form.receiverPhone(), ward, form.street(), makeDefault);
            return existing.getId();
        });
    }

    public void delete(Long customerId, Long addressId) {
        TransactionUtil.execute(em -> {
            userDao.lockActiveCustomer(em, customerId).orElseThrow(ForbiddenException::new);
            AddressEntity existing = addressDao.findOwned(em, addressId, customerId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy địa chỉ"));

            boolean wasDefault = existing.isDefault();
            Long deletedId = existing.getId();
            if (referencedChecker.test(em, deletedId)) {
                existing.archive();
            } else {
                em.remove(existing);
            }

            if (wasDefault) {
                addressDao.findLatestActiveExcluding(em, customerId, deletedId)
                    .ifPresent(nextDefault -> nextDefault.markDefault(true));
            }

            return null;
        });
    }

    public void setDefault(Long customerId, Long addressId) {
        TransactionUtil.execute(em -> {
            userDao.lockActiveCustomer(em, customerId).orElseThrow(ForbiddenException::new);
            AddressEntity existing = addressDao.findOwned(em, addressId, customerId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy địa chỉ"));
            if (!existing.isDefault()) {
                addressDao.clearDefaultForCustomer(em, customerId);
                existing.markDefault(true);
            }
            return null;
        });
    }

    public static boolean resolveDefaultOnUpdate(boolean currentlyDefault, boolean requestedDefault) {
        return currentlyDefault || requestedDefault;
    }

    public static void ensureValidWardRegion(Long parentId, boolean isLeaf, Long expectedProvinceId) {
        if (parentId == null || !isLeaf) {
            throw new ValidationException(Map.of("wardId", "Vui lòng chọn xã/phường hợp lệ"));
        }
        if (expectedProvinceId != null && !expectedProvinceId.equals(parentId)) {
            throw new ValidationException(Map.of("wardId", "Chọn xã/phường thuộc tỉnh/thành phố đã chọn"));
        }
    }

    private RegionEntity requireLeafRegion(EntityManager em, Long wardId, Long provinceId) {
        RegionEntity ward = regionDao.findById(em, wardId)
            .orElseThrow(() -> new ValidationException(Map.of("wardId", "Xã/phường không tồn tại")));

        Long parentId = ward.getParent() == null ? null : ward.getParent().getId();
        ensureValidWardRegion(parentId, regionDao.isLeaf(em, wardId), provinceId);
        return ward;
    }
}
