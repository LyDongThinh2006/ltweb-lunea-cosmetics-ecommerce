package com.lunea.dto;

import com.lunea.entity.AddressEntity;
import com.lunea.entity.RegionEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class AddressDTO {
    private final Long id;
    private final String receiverName;
    private final String receiverPhone;
    private final Long provinceId;
    private final Long wardId;
    private final String street;
    private final String fullAddress;
    private final boolean isDefault;

    public static AddressDTO from(AddressEntity entity) {
        RegionEntity ward = entity.getWard();
        RegionEntity province = ward.getParent();
        Long provinceId = province == null ? null : province.getId();
        String full = province == null ? entity.getStreet() + ", " + ward.getName() : entity.getStreet()
            + ", " + ward.getName() + ", " + province.getName();

        return new AddressDTO(
            entity.getId(),
            entity.getReceiverName(),
            entity.getReceiverPhone(),
            provinceId,
            ward.getId(),
            entity.getStreet(),
            full,
            entity.isDefault()
        );
    }
}
