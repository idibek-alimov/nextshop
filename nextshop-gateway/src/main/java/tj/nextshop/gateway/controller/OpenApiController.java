package tj.nextshop.gateway.controller;


import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@RestController
public class OpenApiController {

    @Autowired
    private DiscoveryClient discoveryClient;

    @Autowired
    private WebClient.Builder webClientBuilder;

    /**
     * Aggregates OpenAPI definitions from all registered microservices
     */
    @GetMapping("/v3/api-docs")
    public Mono<Map<String, Object>> getAggregatedApiDocs() {
        List<String> services = discoveryClient.getServices();

        log.info("Aggregating API docs from services: {}", services);

        List<Mono<Map<String, Object>>> apiDocMonos = services.stream()
                .filter(serviceName -> !serviceName.equals("nextshop-gateway")
                        && !serviceName.equals("nextshop-discovery"))
                .map(this::getServiceApiDocs)
                .collect(Collectors.toList());

        return Mono.zip(apiDocMonos, objects -> {
            Map<String, Object> aggregated = new HashMap<>();
            aggregated.put("openapi", "3.0.1");
            aggregated.put("info", createAggregatedInfo());

            Map<String, Object> paths = new HashMap<>();
            List<Object> components = new ArrayList<>();

            for (Object obj : objects) {
                if (obj instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> apiDoc = (Map<String, Object>) obj;

                    if (apiDoc.containsKey("paths")) {
                        @SuppressWarnings("unchecked")
                        Map<String, Object> servicePaths = (Map<String, Object>) apiDoc.get("paths");
                        paths.putAll(servicePaths);
                    }

                    if (apiDoc.containsKey("components")) {
                        components.add(apiDoc.get("components"));
                    }
                }
            }

            aggregated.put("paths", paths);
            if (!components.isEmpty()) {
                aggregated.put("components", components.get(0)); // Simplified
            }

            return aggregated;
        }).onErrorResume(e -> {
            log.error("Error aggregating API docs", e);
            return Mono.just(Map.of(
                    "error", "Unable to aggregate API documentation",
                    "message", e.getMessage()
            ));
        });
    }

    private Mono<Map<String, Object>> getServiceApiDocs(String serviceName) {
        List<ServiceInstance> instances = discoveryClient.getInstances(serviceName);

        if (instances.isEmpty()) {
            log.warn("No instances found for service: {}", serviceName);
            return Mono.just(new HashMap<>());
        }

        ServiceInstance instance = instances.get(0);
        String url = instance.getUri() + "/v3/api-docs";

        log.debug("Fetching API docs from: {}", url);

        return webClientBuilder.build()
                .get()
                .uri(url)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                .onErrorResume(e -> {
                    log.warn("Failed to fetch API docs from {}: {}", serviceName, e.getMessage());
                    return Mono.just(new HashMap<>());
                });
    }

    private Map<String, Object> createAggregatedInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("title", "NextShop API Gateway - Aggregated API Documentation");
        info.put("description", "This aggregates API documentation from all NextShop microservices");
        info.put("version", "1.0.0");

        Map<String, String> contact = new HashMap<>();
        contact.put("name", "NextShop Team");
        contact.put("email", "support@nextshop.com");
        info.put("contact", contact);

        return info;
    }
}
