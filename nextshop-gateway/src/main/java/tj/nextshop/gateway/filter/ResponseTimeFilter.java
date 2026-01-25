package tj.nextshop.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Slf4j
@Component
public class ResponseTimeFilter extends AbstractGatewayFilterFactory<ResponseTimeFilter.Config> {

    public ResponseTimeFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            long startTime = System.currentTimeMillis();

            return chain.filter(exchange).then(Mono.fromRunnable(() -> {
                long endTime = System.currentTimeMillis();
                long duration = endTime - startTime;

                log.info("Request to {} took {} ms",
                        exchange.getRequest().getURI(),
                        duration);

                exchange.getResponse().getHeaders().add("X-Response-Time", duration + "ms");
            }));
        };
    }

    public static class Config {
        // Configuration properties if needed
    }
}