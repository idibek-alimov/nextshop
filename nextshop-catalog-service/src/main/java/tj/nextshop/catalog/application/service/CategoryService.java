package tj.nextshop.catalog.application.service;

import tj.nextshop.catalog.application.port.in.CategoryUseCase;
import tj.nextshop.catalog.application.port.out.CacheRepository;
import tj.nextshop.catalog.application.port.out.CategoryRepository;
import tj.nextshop.catalog.domain.exception.CategoryNotFoundException;
import tj.nextshop.catalog.domain.model.Category;
import tj.nextshop.common.exception.DuplicateResourceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryService implements CategoryUseCase {

    private final CategoryRepository categoryRepository;
    private final CacheRepository cacheRepository;

    @Value("${cache.category.ttl:600}")
    private long cacheTtl;

    private static final String CACHE_KEY_PREFIX = "category:";

    @Override
    public Category createCategory(Category category) {
        log.info("Creating category: {}", category.getName());

        // Validate uniqueness
        if (categoryRepository.existsBySlug(category.getSlug())) {
            throw new DuplicateResourceException("Category", "slug", category.getSlug());
        }

        category.setCreatedAt(LocalDateTime.now());
        category.setUpdatedAt(LocalDateTime.now());

        Category savedCategory = categoryRepository.save(category);
        cacheCategory(savedCategory);

        log.info("Category created successfully: {}", savedCategory.getId());
        return savedCategory;
    }

    @Override
    public Category updateCategory(String id, Category category) {
        log.info("Updating category: {}", id);

        Category existingCategory = getCategoryById(id);

        existingCategory.setName(category.getName());
        existingCategory.setDescription(category.getDescription());
        existingCategory.setImageUrl(category.getImageUrl());
        existingCategory.setDisplayOrder(category.getDisplayOrder());
        existingCategory.setActive(category.getActive());
        existingCategory.setUpdatedAt(LocalDateTime.now());

        Category updatedCategory = categoryRepository.save(existingCategory);
        cacheCategory(updatedCategory);

        log.info("Category updated successfully: {}", id);
        return updatedCategory;
    }

    @Override
    public Category getCategoryById(String id) {
        log.debug("Getting category by ID: {}", id);

        String cacheKey = CACHE_KEY_PREFIX + id;
        return cacheRepository.get(cacheKey, Category.class)
                .orElseGet(() -> {
                    Category category = categoryRepository.findById(id)
                            .orElseThrow(() -> new CategoryNotFoundException(id));
                    cacheCategory(category);
                    return category;
                });
    }

    @Override
    public Category getCategoryBySlug(String slug) {
        log.debug("Getting category by slug: {}", slug);
        return categoryRepository.findBySlug(slug)
                .orElseThrow(() -> new CategoryNotFoundException(slug));
    }

    @Override
    public List<Category> getRootCategories() {
        log.debug("Getting root categories");
        return categoryRepository.findRootCategories(true);
    }

    @Override
    public List<Category> getChildCategories(String parentId) {
        log.debug("Getting child categories for parent: {}", parentId);
        return categoryRepository.findByParentId(parentId, true);
    }

    @Override
    public Page<Category> getAllCategories(Pageable pageable) {
        log.debug("Getting all categories, page: {}", pageable.getPageNumber());
        return categoryRepository.findAll(pageable);
    }

    @Override
    public void deleteCategory(String id) {
        log.info("Deleting category: {}", id);

        getCategoryById(id);
        categoryRepository.deleteById(id);
        cacheRepository.delete(CACHE_KEY_PREFIX + id);

        log.info("Category deleted successfully: {}", id);
    }

    private void cacheCategory(Category category) {
        String cacheKey = CACHE_KEY_PREFIX + category.getId();
        cacheRepository.save(cacheKey, category, Duration.ofSeconds(cacheTtl));
    }
}
