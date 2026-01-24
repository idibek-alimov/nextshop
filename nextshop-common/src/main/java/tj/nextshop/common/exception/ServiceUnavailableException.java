package tj.nextshop.common.exception;

import tj.nextshop.common.constants.ErrorCodes;

public class ServiceUnavailableException extends BusinessException {

    public ServiceUnavailableException(String serviceName) {
        super(ErrorCodes.SERVICE_UNAVAILABLE,
                String.format("Service %s is currently unavailable", serviceName));
    }

    public ServiceUnavailableException(String serviceName, Throwable cause) {
        super(ErrorCodes.SERVICE_UNAVAILABLE,
                String.format("Service %s is currently unavailable", serviceName),
                cause);
    }
}