package tj.nextshop.inventory.application.port.out;

public interface EventPublisher {

    void publishStockReserved(Object event);

    void publishStockReleased(Object event);

    void publishStockUpdated(Object event);
}
