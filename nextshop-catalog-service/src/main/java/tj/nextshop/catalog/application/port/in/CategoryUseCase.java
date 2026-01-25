package tj.nextshop.catalog.application.port.in;


import tj.nextshop.catalog.domain.model.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CategoryUseCase {

    Category createCategory(Category category);

    Category updateCategory(String id, Category category);

    Category getCategoryById(String id);

    Category getCategoryBySlug(String slug);

    List<Category> getRootCategories();

    List<Category> getChildCategories(String parentId);

    Page<Category> getAllCategories(Pageable pageable);

    void deleteCategory(String id);
}