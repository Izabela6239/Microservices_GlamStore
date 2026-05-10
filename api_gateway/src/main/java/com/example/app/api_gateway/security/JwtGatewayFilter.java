package com.example.app.api_gateway.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

@Component
public class JwtGatewayFilter implements GlobalFilter, Ordered {
    private static final List<String> PUBLIC_PATHS = List.of(
            "/api/auth/login",
            "/api/users/register",
            "/api/users/register-employee",
            "/api/catalog",
            "/api/inventory/public"
    );

    private final String secretKey;

    public JwtGatewayFilter(@Value("${gateway.jwt.secret}") String secretKey) {
        this.secretKey = secretKey;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        if (exchange.getRequest().getMethod() == HttpMethod.OPTIONS) {
            return chain.filter(exchange);
        }

        String path = exchange.getRequest().getPath().pathWithinApplication().value();
        ServerHttpRequest cleanRequest = exchange.getRequest()
                .mutate()
                .headers(headers -> {
                    headers.remove("X-User-Role");
                    headers.remove("X-Authenticated-User");
                    headers.remove("X-Store-Id");
                })
                .build();

        if (isPublic(path)) {
            return chain.filter(exchange.mutate().request(cleanRequest).build());
        }

        String authHeader = cleanRequest.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        try {
            Claims claims = parseClaims(authHeader.substring(7));
            String username = claims.getSubject();
            String role = claims.get("role", String.class);
            Integer storeId = claims.get("storeId", Integer.class);

            ServerHttpRequest.Builder authenticatedRequestBuilder = cleanRequest.mutate()
                    .header("X-Authenticated-User", username)
                    .header("X-User-Role", role == null ? "CLIENT" : role);
            if (storeId != null) {
                authenticatedRequestBuilder.header("X-Store-Id", storeId.toString());
            }

            return chain.filter(exchange.mutate().request(authenticatedRequestBuilder.build()).build());
        } catch (JwtException | IllegalArgumentException exception) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
    }

    @Override
    public int getOrder() {
        return -1;
    }

    private boolean isPublic(String path) {
        return PUBLIC_PATHS.stream().anyMatch(path::startsWith);
    }

    private Claims parseClaims(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8)))
                .build()
                .parseClaimsJws(token)
                .getBody();
        if (claims.getExpiration() == null || claims.getExpiration().before(new Date())) {
            throw new JwtException("Token expirat.");
        }
        return claims;
    }
}
