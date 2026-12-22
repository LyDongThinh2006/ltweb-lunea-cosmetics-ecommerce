package com.lunea.dto;

import com.lunea.entity.ProductAttributeEntity;
import com.lunea.entity.ProductAttributeValueEntity;
import java.util.List;
import lombok.Getter;

@Getter
public final class AttributeDTO {
    private final Long id;
    private final String name;
    private final List<ValueDTO> values;

    public AttributeDTO(Long id, String name, List<ValueDTO> values) {
        this.id = id;
        this.name = name;
        this.values = values == null ? List.of() : List.copyOf(values);
    }

    public static AttributeDTO from(
            ProductAttributeEntity attribute,
            List<ProductAttributeValueEntity> valueEntities) {
        List<ValueDTO> items = valueEntities == null
                ? List.of()
                : valueEntities.stream().map(ValueDTO::from).toList();
        return new AttributeDTO(attribute.getId(), attribute.getName(), items);
    }

    @Getter
    public static final class ValueDTO {
        private final Long id;
        private final Long attributeId;
        private final String value;

        public ValueDTO(Long id, Long attributeId, String value) {
            this.id = id;
            this.attributeId = attributeId;
            this.value = value;
        }

        public static ValueDTO from(ProductAttributeValueEntity entity) {
            return new ValueDTO(
                    entity.getId(),
                    entity.getAttribute().getId(),
                    entity.getValue());
        }
    }
}
