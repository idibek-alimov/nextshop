package tj.nextshop.cart.application.port.out;


public interface EventPublisher {

    void publishCartUpdated(Object event);
}