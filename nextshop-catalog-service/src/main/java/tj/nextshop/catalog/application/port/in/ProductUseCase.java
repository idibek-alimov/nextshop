package tj.nextshop.catalog.application.port.in;


import tj.nextshop.catalog.domain.model.Product;
import tj.nextshop.catalog.domain.model.ProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductUseCase {

    Product createProduct(Product product);

    Product updateProduct(String id, Product product);

    Product getProductById(String id);

    Product getProductBySku(String sku);

    Page<Product> getAllProducts(Pageable pageable);

    Page<Product> getProductsByCategory(String categoryId, Pageable pageable);

    Page<Product> getProductsByStatus(ProductStatus status, Pageable pageable);

    void deleteProduct(String id);

    void incrementViewCount(String id);
}
