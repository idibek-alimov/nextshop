package tj.nextshop.catalog.domain.exception;

import tj.nextshop.common.exception.ResourceNotFoundException;

public class ProductNotFoundException extends ResourceNotFoundException {

    public ProductNotFoundException(String id) {
        super("Product", "id", id);
    }

    public ProductNotFoundException(String field, String value) {
        super("Product", field, value);
    }
}
