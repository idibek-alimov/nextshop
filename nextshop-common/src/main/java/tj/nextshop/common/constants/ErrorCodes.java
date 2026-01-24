package tj.nextshop.common.constants;

public final class ErrorCodes {

    // General Errors
    public static final String INTERNAL_SERVER_ERROR = "NS-500";
    public static final String BAD_REQUEST = "NS-400";
    public static final String UNAUTHORIZED = "NS-401";
    public static final String FORBIDDEN = "NS-403";
    public static final String NOT_FOUND = "NS-404";
    public static final String CONFLICT = "NS-409";
    public static final String VALIDATION_ERROR = "NS-422";

    // Business Logic Errors
    public static final String RESOURCE_NOT_FOUND = "NS-1001";
    public static final String DUPLICATE_RESOURCE = "NS-1002";
    public static final String INVALID_REQUEST = "NS-1003";
    public static final String SERVICE_UNAVAILABLE = "NS-1004";

    // User Service Errors
    public static final String USER_NOT_FOUND = "NS-2001";
    public static final String USER_ALREADY_EXISTS = "NS-2002";
    public static final String INVALID_CREDENTIALS = "NS-2003";

    // Product Service Errors
    public static final String PRODUCT_NOT_FOUND = "NS-3001";
    public static final String INSUFFICIENT_STOCK = "NS-3002";

    // Order Service Errors
    public static final String ORDER_NOT_FOUND = "NS-4001";
    public static final String INVALID_ORDER_STATE = "NS-4002";

    // Payment Service Errors
    public static final String PAYMENT_FAILED = "NS-5001";
    public static final String PAYMENT_NOT_FOUND = "NS-5002";

    private ErrorCodes() {
        throw new AssertionError("Cannot instantiate constants class");
    }
}
