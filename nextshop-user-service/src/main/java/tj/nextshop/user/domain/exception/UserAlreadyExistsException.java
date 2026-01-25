package tj.nextshop.user.domain.exception;

import tj.nextshop.common.exception.DuplicateResourceException;

public class UserAlreadyExistsException extends DuplicateResourceException {

    public UserAlreadyExistsException(String field, String value) {
        super("User", field, value);
    }
}
