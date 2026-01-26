package tj.nextshop.inventory.adapter.out.persistence;


import tj.nextshop.inventory.adapter.out.persistence.entity.InventoryEntity;
import tj.nextshop.inventory.domain.model.Inventory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface InventoryMapper {

    @Mapping(target = "availableQuantity", expression = "java(entity.getAvailableQuantity())")
    Inventory toDomain(InventoryEntity entity);

    InventoryEntity toEntity(Inventory domain);
}
