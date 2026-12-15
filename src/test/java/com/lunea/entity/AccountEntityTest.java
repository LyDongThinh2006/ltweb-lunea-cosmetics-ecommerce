package com.lunea.entity;

import com.lunea.entity.enums.EUserStatus;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccountEntityTest {
    @Test
    void customerStartsActiveAndNormalizesEmailToLowercase() {
        CustomerEntity customer = CustomerEntity.create("Nguyen An", "  An@Lunea.VN ", "hash", "0901234567");
        assertEquals("an@lunea.vn", customer.getEmail());
        assertEquals(EUserStatus.ACTIVE, customer.getStatus());
        assertTrue(customer.isActive());
        assertNotNull(customer.getCreatedAt());
    }

    @Test
    void lockAndUnlockToggleUserStatus() {
        RoleEntity adminRole = new RoleEntity("ADMIN", "Quản trị hệ thống");
        EmployeeEntity employee = EmployeeEntity.create(
            "Admin", "admin@lunea.vn", "hash", "0900000001", LocalDate.of(2026, 1, 1), adminRole);
        employee.lock();
        assertEquals(EUserStatus.LOCKED, employee.getStatus());
        assertFalse(employee.isActive());
        employee.unlock();
        assertTrue(employee.isActive());
    }

    @Test
    void archivingAddressClearsDefaultFlag() {
        CustomerEntity customer = CustomerEntity.create("An", "an@lunea.vn", "hash", "0901234567");
        RegionEntity hcm = new RegionEntity("TP. Hồ Chí Minh", 1, null);
        RegionEntity ward = new RegionEntity("Phường Bến Nghé", 2, hcm);
        AddressEntity address = AddressEntity.create(customer, "An", "0901234567", ward, "12 Lê Lợi", true);
        address.archive();
        assertTrue(address.isArchived());
        assertFalse(address.isDefault());
    }
}
