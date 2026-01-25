package tj.nextshop.user.application.port.out;


public interface EventPublisher {

    void publishUserRegistered(Object event);

    void publishUserUpdated(Object event);
}
