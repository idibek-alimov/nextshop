package tj.nextshop.catalog.adapter.out.persistence;

import tj.nextshop.catalog.adapter.out.persistence.document.ProductDocument;
import tj.nextshop.catalog.domain.model.Product;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ProductMapper {

    Product toDomain(ProductDocument document);

    ProductDocument toDocument(Product domain);
}
