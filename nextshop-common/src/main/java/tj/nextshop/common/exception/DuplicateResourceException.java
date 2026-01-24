package tj.nextshop.common.exception;

import tj.nextshop.common.constants.ErrorCodes;

public class DuplicateResourceException extends BusinessException {

    public DuplicateResourceException(String message) {
        super(ErrorCodes.DUPLICATE_RESOURCE, message);
    }

    public DuplicateResourceException(String resourceName, String fieldName, Object fieldValue) {
        super(ErrorCodes.DUPLICATE_RESOURCE,
                String.format("%s already exists with %s: '%s'", resourceName, fieldName, fieldValue));
    }
}
