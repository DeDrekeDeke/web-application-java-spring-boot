package ee.taltech.iti0302_backend.mapper;

import ee.taltech.iti0302_backend.model.InventoryItem;
import ee.taltech.iti0302_backend.payload.InventoryItemDto;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface InventoryItemMapper {
    
    @Mapping(target = "userId", source = "user.id")
    InventoryItemDto toDto(InventoryItem inventoryItem);

    @InheritInverseConfiguration
    InventoryItem toEntity(InventoryItemDto dto);
}
