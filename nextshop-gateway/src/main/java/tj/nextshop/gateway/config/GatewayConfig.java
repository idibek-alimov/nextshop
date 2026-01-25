package tj.nextshop.gateway.config;

import tj.nextshop.gateway.filter.JwtAuthenticationFilter;
import tj.nextshop.gateway.filter.LoggingFilter;
import tj.nextshop.gateway.filter.ResponseTimeFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class GatewayConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final LoggingFilter loggingFilter;
    private final ResponseTimeFilter responseTimeFilter;

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("gateway-health", r -> r
                        .path("/actuator/**")
                        .filters(f -> f
                                .filter(responseTimeFilter.apply(new ResponseTimeFilter.Config()))
                        )
                        .uri("no://op")
                )
                .build();
    }
}
