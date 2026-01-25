package tj.nextshop.user.domain.exception;

import tj.nextshop.common.constants.ErrorCodes;
import tj.nextshop.common.exception.BusinessException;

public class InvalidTokenException extends BusinessException {

    public InvalidTokenException(String message) {
        super(ErrorCodes.INVALID_REQUEST, message);
    }
}
