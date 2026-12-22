package com.lunea.dto;

import com.lunea.entity.CategoryEntity;
import lombok.Getter;

@Getter
public final class CategoryDTO {
    private final Long id;
    private final String name;
    private final String slug;
    private final String description;
    private final Long parentId;
    private final String parentName;

    public CategoryDTO(
            Long id,
            String name,
            String slug,
            String description,
            Long parentId,
            String parentName) {
        this.id = id;
        this.name = name;
        this.slug = slug;
        this.description = description;
        this.parentId = parentId;
        this.parentName = parentName;
    }

    public static CategoryDTO from(CategoryEntity category) {
        CategoryEntity parent = category.getParent();
        return new CategoryDTO(
                category.getId(),
                category.getName(),
                category.getSlug(),
                category.getDescription(),
                parent == null ? null : parent.getId(),
                parent == null ? null : parent.getName());
    }

    public String getDisplayName() {
        return parentName == null ? name : parentName + " / " + name;
    }
}
