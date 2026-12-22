package com.lunea.dto;

import lombok.Getter;
import java.io.Serializable;

@Getter
public class SessionUserDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Long id;
    private final String fullName;
    private final String type; // CUSTOMER | EMPLOYEE
    private final String role; // null nếu là khách

    public SessionUserDTO(Long id, String fullName, String type, String role) {
        this.id = id;
        this.fullName = fullName;
        this.type = type;
        this.role = role;
    }

    public boolean isCustomer() {
        return "CUSTOMER".equals(type);
    }
}
