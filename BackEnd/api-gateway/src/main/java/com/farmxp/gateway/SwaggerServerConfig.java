
package com.farmxp.gateway;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

@Configuration
public class SwaggerServerConfig {

    private final ObjectMapper objectMapper;

    public SwaggerServerConfig(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Bean
    public RouteLocator authSwaggerRoute(RouteLocatorBuilder builder) {

        return builder.routes()
            .route("auth-swagger", route -> route
                .path("/swagger/auth/**")
                .filters(filters -> filters
                    .rewritePath(
                        "/swagger/auth/(?<segment>.*)",
                        "/${segment}"
                    )
                    .modifyResponseBody(
                        String.class,
                        String.class,
                        (exchange, body) -> rewriteServerUrl(exchange, body)
                    )
                )
                .uri("lb://AUTH-SERVICE")
            )
            .build();
    }

    private Mono<String> rewriteServerUrl(
            ServerWebExchange exchange, String body) {

        if (body == null) {
            return Mono.empty();
        }

        try {
            JsonNode json = objectMapper.readTree(body);

            if (!(json instanceof ObjectNode)) {
                return Mono.just(body);
            }

            String scheme = getHeader(exchange, "X-Forwarded-Proto");
            String host = getHeader(exchange, "X-Forwarded-Host");

            if (scheme == null) {
                scheme = exchange.getRequest().getURI().getScheme();
            }

            if (host == null) {
                host = getHeader(exchange, "Host");
            }

            if (scheme == null || host == null) {
                return Mono.just(body);
            }

            ObjectNode root = (ObjectNode) json;

            root.putArray("servers")
                .addObject()
                .put("url", scheme + "://" + host)
                .put("description", "FarmXP API Gateway");

            return Mono.just(objectMapper.writeValueAsString(root));

        } catch (Exception exception) {
            return Mono.error(exception);
        }
    }

    private String getHeader(
            ServerWebExchange exchange, String headerName) {

        String value = exchange.getRequest()
            .getHeaders()
            .getFirst(headerName);

        if (value == null || value.isBlank()) {
            return null;
        }

        return value.split(",")[0].trim();
    }
}
