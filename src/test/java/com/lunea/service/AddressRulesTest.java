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
}
