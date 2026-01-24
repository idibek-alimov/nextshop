package tj.nextshop.common.exception;

import tj.nextshop.common.constants.ErrorCodes;

public class InvalidRequestException extends BusinessException {

    public InvalidRequestException(String message) {
        super(ErrorCodes.INVALID_REQUEST, message);
    }
}