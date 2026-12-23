package com.lunea.service;

import com.lunea.controller.client.RegionController;
import com.lunea.dto.AddressFormDTO;
import com.lunea.dto.RegionDTO;
import com.lunea.exception.ValidationException;
import com.lunea.util.ValidationUtil;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AddressRulesTest {
    @AfterAll
    static void closeValidator() {
        ValidationUtil.close();
    }

    @Test
    void rejectsShortStreetAndInvalidReceiverPhone() {
        AddressFormDTO form = new AddressFormDTO(null, "An", "090123", 10L, "123", false);
        ValidationException ex = assertThrows(ValidationException.class, () -> ValidationUtil.check(form));
        assertTrue(ex.getErrors().containsKey("receiverPhone"));
        assertTrue(ex.getErrors().containsKey("street"));
    }

    @Test
    void acceptsValidAddressForm() {
        AddressFormDTO form = new AddressFormDTO(null, "Nguyen An", "0901234567", 10L, "12 Đường Lê Lợi", true);
        assertDoesNotThrow(() -> ValidationUtil.check(form));
    }

    @Test
    void buildRegionJsonEscapesSpecialCharactersSafely() {
        String json = RegionController.toJson(List.of(new RegionDTO(2L, "Phường \"A\"", 2)));
        assertEquals("[{\"id\":2,\"name\":\"Phường \\\"A\\\"\",\"level\":2}]", json);
    }

    @Test
    void keepsDefaultFlagConsistentWhenUpdatingDefaultAddress() {
        assertTrue(AddressService.resolveDefaultOnUpdate(true, false));
        assertTrue(AddressService.resolveDefaultOnUpdate(true, true));
        assertTrue(AddressService.resolveDefaultOnUpdate(false, true));
        assertFalse(AddressService.resolveDefaultOnUpdate(false, false));
    }

    @Test
    void requiresTwoLevelLeafWardMatchingSelectedProvince() {
        // Tỉnh cấp 1 (parentId == null) không hợp lệ dù không có xã/phường con
        ValidationException rootWithoutChildren = assertThrows(
            ValidationException.class,
            () -> AddressService.ensureValidWardRegion(null, true, null));
        assertTrue(rootWithoutChildren.getErrors().containsKey("wardId"));

        // Node không phải nút lá
        ValidationException nonLeaf = assertThrows(
            ValidationException.class,
            () -> AddressService.ensureValidWardRegion(1L, false, 1L));
        assertTrue(nonLeaf.getErrors().containsKey("wardId"));

        // Xã/phường không thuộc tỉnh đã chọn
        ValidationException mismatchedProvince = assertThrows(
            ValidationException.class,
            () -> AddressService.ensureValidWardRegion(1L, true, 2L));
        assertTrue(mismatchedProvince.getErrors().containsKey("wardId"));

        // Hợp lệ: có cha, là nút lá, khớp tỉnh (hoặc không truyền provinceId)
        assertDoesNotThrow(() -> AddressService.ensureValidWardRegion(1L, true, 1L));
        assertDoesNotThrow(() -> AddressService.ensureValidWardRegion(1L, true, null));
    }
}
