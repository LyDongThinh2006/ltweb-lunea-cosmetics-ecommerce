package com.lunea.dto;

import com.lunea.entity.RoleEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class RoleDTO {
    private final Long id;
    private final String name;
    private final String description;

    public static RoleDTO from(RoleEntity role) {
        return new RoleDTO(
            role.getId(),
            role.getName(),
            role.getDescription() == null ? "" : role.getDescription());
    }
}
