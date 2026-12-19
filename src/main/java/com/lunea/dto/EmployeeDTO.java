package com.lunea.dto;

import com.lunea.entity.EmployeeEntity;
import com.lunea.entity.RoleEntity;
import java.time.format.DateTimeFormatter;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class EmployeeDTO {
    private static final DateTimeFormatter DISPLAY_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final Long id;
    private final String fullName;
    private final String email;
    private final String phone;
    private final String hireDateText;
    private final String hireDateDisplay;
    private final Long roleId;
    private final String roleName;
    private final String roleDescription;
    private final String status;
    private final boolean active;

    public static EmployeeDTO from(EmployeeEntity employee) {
        RoleEntity role = employee.getRole();
        String isoDate = employee.getHireDate() == null ? "" : employee.getHireDate().toString();
        String displayDate = employee.getHireDate() == null ? "" : employee.getHireDate().format(DISPLAY_DATE);
        return new EmployeeDTO(
            employee.getId(),
            employee.getFullName(),
            employee.getEmail(),
            employee.getPhone(),
            isoDate,
            displayDate,
            role.getId(),
            role.getName(),
            role.getDescription() == null ? "" : role.getDescription(),
            employee.getStatus().name(),
            employee.isActive());
    }
}
