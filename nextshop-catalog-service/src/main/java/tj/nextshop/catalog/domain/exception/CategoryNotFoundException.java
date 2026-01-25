package tj.nextshop.catalog.domain.exception;

import tj.nextshop.common.exception.ResourceNotFoundException;

public class CategoryNotFoundException extends ResourceNotFoundException {

    public CategoryNotFoundException(String id) {
        super("Category", "id", id);
    }
}
