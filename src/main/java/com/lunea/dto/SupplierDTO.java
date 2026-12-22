package com.lunea.dto;

import com.lunea.entity.SupplierEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class SupplierDTO {
    private final Long id;
    private final String name;
    private final String phone;
    private final String email;
    private final String address;

    public static SupplierDTO from(SupplierEntity supplier) {
        return new SupplierDTO(
                supplier.getId(),
                supplier.getName(),
                supplier.getPhone(),
                supplier.getEmail(),
                supplier.getAddress());
    }
}
