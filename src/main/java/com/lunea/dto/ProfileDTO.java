package com.lunea.dto;

import com.lunea.entity.CustomerEntity;
import com.lunea.entity.SkinTypeEntity;

public final class ProfileDTO {
    private final Long id;
    private final String fullName;
    private final String email;
    private final String phone;
    private final String dateOfBirthText;
    private final String gender;
    private final Long skinTypeId;
    private final String skinTypeName;

    public ProfileDTO(Long id, String fullName, String email, String phone,
                      String dateOfBirthText, String gender, Long skinTypeId, String skinTypeName) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.dateOfBirthText = dateOfBirthText;
        this.gender = gender;
        this.skinTypeId = skinTypeId;
        this.skinTypeName = skinTypeName;
    }

    public static ProfileDTO from(CustomerEntity customer) {
        SkinTypeEntity skinType = customer.getSkinType();
        return new ProfileDTO(
            customer.getId(),
            customer.getFullName(),
            customer.getEmail(),
            customer.getPhone(),
            customer.getDateOfBirth() == null ? "" : customer.getDateOfBirth().toString(),
            customer.getGender() == null ? "" : customer.getGender().name(),
            skinType == null ? null : skinType.getId(),
            skinType == null ? "" : skinType.getName());
    }

    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getDateOfBirthText() { return dateOfBirthText; }
    public String getGender() { return gender; }
    public Long getSkinTypeId() { return skinTypeId; }
    public String getSkinTypeName() { return skinTypeName; }
}
