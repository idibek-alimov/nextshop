package tj.nextshop.inventory.adapter.out.persistence;


import tj.nextshop.inventory.adapter.out.persistence.entity.ReservationEntity;
import tj.nextshop.inventory.domain.model.Reservation;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ReservationMapper {

    Reservation toDomain(ReservationEntity entity);

    ReservationEntity toEntity(Reservation domain);
}