package com.lunea.dto;

import com.lunea.entity.CustomerEntity;
import com.lunea.entity.SkinTypeEntity;
import java.time.format.DateTimeFormatter;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class CustomerAdminDTO {
    private static final DateTimeFormatter DISPLAY_DATETIME =
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final Long id;
    private final String fullName;
    private final String email;
    private final String phone;
    private final String skinTypeName;
    private final String createdAtText;
    private final String status;
    private final boolean active;

    public static CustomerAdminDTO from(CustomerEntity customer) {
        SkinTypeEntity skinType = customer.getSkinType();
        String createdAt = customer.getCreatedAt() == null
            ? "" : customer.getCreatedAt().format(DISPLAY_DATETIME);
        return new CustomerAdminDTO(
            customer.getId(),
            customer.getFullName(),
            customer.getEmail(),
            customer.getPhone(),
            skinType == null ? "" : skinType.getName(),
            createdAt,
            customer.getStatus().name(),
            customer.isActive());
    }
}
