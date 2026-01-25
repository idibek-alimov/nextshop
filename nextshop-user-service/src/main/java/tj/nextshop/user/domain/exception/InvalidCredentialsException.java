package tj.nextshop.user.domain.exception;
import tj.nextshop.common.constants.ErrorCodes;
import tj.nextshop.common.exception.BusinessException;

public class InvalidCredentialsException extends BusinessException {

    public InvalidCredentialsException() {
        super(ErrorCodes.INVALID_CREDENTIALS, "Invalid username or password");
    }
}