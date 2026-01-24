package tj.nextshop.common.constants;

public final class ServiceNames {

    public static final String DISCOVERY_SERVICE = "nextshop-discovery";
    public static final String GATEWAY_SERVICE = "nextshop-gateway";
    public static final String USER_SERVICE = "nextshop-user-service";
    public static final String PRODUCT_SERVICE = "nextshop-product-service";
    public static final String ORDER_SERVICE = "nextshop-order-service";
    public static final String PAYMENT_SERVICE = "nextshop-payment-service";
    public static final String INVENTORY_SERVICE = "nextshop-inventory-service";
    public static final String NOTIFICATION_SERVICE = "nextshop-notification-service";
    public static final String RECOMMENDATION_SERVICE = "nextshop-recommendation-service";

    private ServiceNames() {
        throw new AssertionError("Cannot instantiate constants class");
    }
}