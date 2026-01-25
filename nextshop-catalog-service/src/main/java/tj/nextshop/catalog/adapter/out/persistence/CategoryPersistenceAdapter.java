package tj.nextshop.catalog.adapter.out.persistence;


import tj.nextshop.catalog.adapter.out.persistence.document.CategoryDocument;
import tj.nextshop.catalog.application.port.out.CategoryRepository;
import tj.nextshop.catalog.domain.model.Category;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class CategoryPersistenceAdapter implements CategoryRepository {

    private final CategoryMongoRepository mongoRepository;
    private final CategoryMapper mapper;

    @Override
    public Category save(Category category) {
        CategoryDocument document = mapper.toDocument(category);
        document = mongoRepository.save(document);
        return mapper.toDomain(document);
    }

    @Override
    public Optional<Category> findById(String id) {
        return mongoRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Category> findBySlug(String slug) {
        return mongoRepository.findBySlug(slug)
                .map(mapper::toDomain);
    }

    @Override
    public List<Category> findByParentId(String parentId, Boolean active) {
        return mongoRepository.findByParentIdAndActiveOrderByDisplayOrderAsc(parentId, active)
                .stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Category> findRootCategories(Boolean active) {
        return mongoRepository.findByActiveOrderByDisplayOrderAsc(active)
                .stream()
                .filter(doc -> doc.getParentId() == null || doc.getParentId().isEmpty())
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Page<Category> findAll(Pageable pageable) {
        return mongoRepository.findAll(pageable)
                .map(mapper::toDomain);
    }

    @Override
    public Page<Category> findByActive(Boolean active, Pageable pageable) {
        return mongoRepository.findByActive(active, pageable)
                .map(mapper::toDomain);
    }

    @Override
    public Page<Category> searchByName(String searchTerm, Boolean active, Pageable pageable) {
        return mongoRepository.searchByNameAndActive(searchTerm, active, pageable)
                .map(mapper::toDomain);
    }

    @Override
    public boolean existsBySlug(String slug) {
        return mongoRepository.existsBySlug(slug);
    }

    @Override
    public boolean existsByName(String name) {
        return mongoRepository.existsByName(name);
    }

    @Override
    public void deleteById(String id) {
        mongoRepository.deleteById(id);
    }
}