package tj.nextshop.user.adapter.out.persistence;


import tj.nextshop.user.adapter.out.persistence.entity.UserEntity;
import tj.nextshop.user.domain.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserMapper {

    User toDomain(UserEntity entity);

    UserEntity toEntity(User domain);
}