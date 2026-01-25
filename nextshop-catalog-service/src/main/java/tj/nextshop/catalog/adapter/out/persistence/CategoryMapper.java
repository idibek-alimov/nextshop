package tj.nextshop.catalog.adapter.out.persistence;


import tj.nextshop.catalog.adapter.out.persistence.document.CategoryDocument;
import tj.nextshop.catalog.domain.model.Category;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CategoryMapper {

    Category toDomain(CategoryDocument document);

    CategoryDocument toDocument(Category domain);
}