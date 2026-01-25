package tj.nextshop.catalog.adapter.out.persistence;


import tj.nextshop.catalog.adapter.out.persistence.document.CategoryDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryMongoRepository extends MongoRepository<CategoryDocument, String> {

    Optional<CategoryDocument> findBySlug(String slug);

    List<CategoryDocument> findByParentIdAndActiveOrderByDisplayOrderAsc(String parentId, Boolean active);

    List<CategoryDocument> findByActiveOrderByDisplayOrderAsc(Boolean active);

    Page<CategoryDocument> findByActive(Boolean active, Pageable pageable);

    @Query("{ '$text': { '$search': ?0 }, 'active': ?1 }")
    Page<CategoryDocument> searchByNameAndActive(String searchTerm, Boolean active, Pageable pageable);

    boolean existsBySlug(String slug);

    boolean existsByName(String name);
}