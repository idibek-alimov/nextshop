package tj.nextshop.catalog.application.port.out;


import tj.nextshop.catalog.domain.model.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository {

    Category save(Category category);

    Optional<Category> findById(String id);

    Optional<Category> findBySlug(String slug);

    List<Category> findByParentId(String parentId, Boolean active);

    List<Category> findRootCategories(Boolean active);

    Page<Category> findAll(Pageable pageable);

    Page<Category> findByActive(Boolean active, Pageable pageable);

    Page<Category> searchByName(String searchTerm, Boolean active, Pageable pageable);

    boolean existsBySlug(String slug);

    boolean existsByName(String name);

    void deleteById(String id);
}
