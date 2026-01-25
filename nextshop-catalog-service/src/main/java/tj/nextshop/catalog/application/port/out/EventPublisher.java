package tj.nextshop.catalog.application.port.out;

public interface EventPublisher {

    void publishProductCreated(Object event);

    void publishProductUpdated(Object event);

    void publishProductDeleted(Object event);
}
