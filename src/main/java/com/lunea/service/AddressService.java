package com.lunea.service;

import com.lunea.dao.AddressDAO;
import com.lunea.dao.OrderDAO;
import com.lunea.dao.RegionDAO;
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
import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Map;
import java.util.function.BiPredicate;

public class AddressService {
    private final AddressDAO addressDao = new AddressDAO();
    private final RegionDAO regionDao = new RegionDAO();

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
        return TransactionUtil.execute(em -> {
            CustomerEntity customer = lockActiveCustomer(em, customerId);
            RegionEntity ward = requireLeafRegion(em, form.wardId());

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
        return TransactionUtil.execute(em -> {
           CustomerEntity customer = lockActiveCustomer(em, customerId);
           AddressEntity existing = addressDao.findOwned(em, addressId, customerId)
               .orElseThrow(() -> new NotFoundException("Không tìm thấy địa chỉ"));

            RegionEntity ward = requireLeafRegion(em, form.wardId());

            if (form.isDefault()) {
                addressDao.clearDefaultForCustomer(em, customerId);
            }

            if (referencedChecker.test(em, existing.getId())) {
                boolean keepDefault = form.isDefault() || existing.isDefault();
                existing.archive();

                AddressEntity replacement = AddressEntity.create(
                    customer, form.receiverName(), form.receiverPhone(), ward, form.street(), keepDefault
                );
                em.persist(replacement);
                em.flush();
                return replacement.getId();
            }

            existing.update(form.receiverName(), form.receiverPhone(), ward, form.street(), form.isDefault());
            return existing.getId();
        });
    }

    public void delete(Long customerId, Long addressId) {
        TransactionUtil.execute(em -> {
            lockActiveCustomer(em, customerId);
            AddressEntity existing = addressDao.findOwned(em, addressId, customerId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy địa chỉ"));

            if(referencedChecker.test(em, existing.getId())) {
                existing.archive();
            } else {
                em.remove(existing);
            }

            return null;
        });
    }

    public void setDefault(Long customerId, Long addressId) {
        TransactionUtil.execute(em -> {
            lockActiveCustomer(em, customerId);
            AddressEntity existing = addressDao.findOwned(em, addressId, customerId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy địa chỉ"));
            addressDao.clearDefaultForCustomer(em, customerId);
            existing.markDefault(true);
            return null;
        });
    }

    private CustomerEntity lockActiveCustomer(EntityManager em, Long customerId) {
        CustomerEntity customer = em.find(CustomerEntity.class, customerId, LockModeType.PESSIMISTIC_WRITE);
        if (customer == null || !customer.isActive()) {
            throw new ForbiddenException();
        }

        return customer;
    }

    private RegionEntity requireLeafRegion(EntityManager em, Long wardId) {
        RegionEntity ward = regionDao.findById(em, wardId)
            .orElseThrow(() -> new ValidationException(Map.of("wardId", "Xã/phường không tồn tại")));

        if (!regionDao.isLeaf(em, wardId)) {
            throw new ValidationException(Map.of("wardId", "Vui lòng chọn xã/phường hợp lệ"));
        }
        return ward;
    }
}
