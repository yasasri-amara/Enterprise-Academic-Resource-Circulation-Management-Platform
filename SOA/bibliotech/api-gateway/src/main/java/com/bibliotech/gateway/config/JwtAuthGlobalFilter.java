package com.bibliotech.gateway.config;

import com.bibliotech.gateway.security.JwtService;
import io.jsonwebtoken.Claims;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class JwtAuthGlobalFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthGlobalFilter.class);

    private final JwtService jwtService;

    public JwtAuthGlobalFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().value();
        String method = request.getMethod().name();

        if (isPublic(method, path)) {
            return chain.filter(exchange);
        }

        String authorization = request.getHeaders().getFirst("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return reject(exchange, HttpStatus.UNAUTHORIZED, "Missing or invalid JWT");
        }

        String token = authorization.substring(7);
        if (!jwtService.isTokenValid(token)) {
            return reject(exchange, HttpStatus.UNAUTHORIZED, "Invalid or expired JWT");
        }

        Claims claims;
        try {
            claims = jwtService.parseToken(token);
        } catch (Exception ex) {
            return reject(exchange, HttpStatus.UNAUTHORIZED, "Invalid or expired JWT");
        }

        String role = claims.get("role", String.class);
        String username = claims.getSubject();

        if (!isRoleAllowed(method, path, role)) {
            return reject(exchange, HttpStatus.FORBIDDEN, "Insufficient role for this operation");
        }

        ServerHttpRequest mutated;
//        
        if (path.startsWith("/auth/") || path.startsWith("/api/auth/")) {
            mutated = request;
        } else {
            mutated = request.mutate()
                    .headers(headers -> {
                        headers.remove("Authorization");
                        headers.set("X-User-Name", username);
                        headers.set("X-User-Role", role);
                    })
                    .build();
        }

        log.info("GATEWAY -> {} {} as {} ({})", method, path, username, role);
        return chain.filter(exchange.mutate().request(mutated).build());
    }

//    private boolean isPublic(String method, String path) {
//        if ("POST".equals(method) && (path.equals("/auth/login") || path.equals("/auth/register"))) {
//            return true;
//        }
//        return false;
//    }

//private boolean isPublic(String method, String path) {
//
//    // Actuator health endpoints - no JWT required
//    if (path.equals("/actuator/health")
//            || path.startsWith("/actuator/health/")
//            || path.equals("/actuator/info")) {
//        return true;
//    }
//
//    // Login and registration - no JWT required
//    if ("POST".equals(method)
//            && (path.equals("/auth/login")
//            || path.equals("/auth/register"))) {
//        return true;
//    }
//
//    return false;
//}

private boolean isPublic(String method, String path) {

    // Actuator endpoints
    if (path.equals("/actuator/health")
            || path.startsWith("/actuator/health/")
            || path.equals("/actuator/info")) {
        return true;
    }

    // Public login and registration endpoints
    if ("POST".equals(method)) {
        return path.equals("/api/auth/login")
                || path.equals("/api/auth/register")
                || path.equals("/auth/login")
                || path.equals("/auth/register");
    }

    return false;
}



    private boolean isRoleAllowed(String method, String path, String role) {
        if (path.equals("/auth/users")) {
            return "ADMIN".equalsIgnoreCase(role);
        }
        if (isBookWrite(method, path) || path.equals("/rentals/active")
                || path.equals("/rentals/overdue/check")
                || (path.equals("/fines") && "GET".equals(method))
                || (path.equals("/fines/record") && "POST".equals(method))
                || (path.equals("/rentals") && "GET".equals(method))) {
            return "ADMIN".equalsIgnoreCase(role) || "LIBRARIAN".equalsIgnoreCase(role);
        }
        return true;
    }

    private boolean isBookWrite(String method, String path) {
        if (path.startsWith("/books/")) {
            if ("POST".equals(method)) {
                return true;
            }
            if ("PUT".equals(method)) {
                String[] parts = path.split("/");
                if (parts.length >= 4) {
                    String sub = parts[3];
                    if (sub.equals("borrow") || sub.equals("return")) {
                        return true;
                    }
                }
                return true;
            }
            if ("DELETE".equals(method)) {
                return true;
            }
        }
        return false;
    }

    private Mono<Void> reject(ServerWebExchange exchange, HttpStatus status, String message) {
        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        String json = null;
        try {
            json = new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(body);
        } catch (Exception ex) {
            json = "{}";
        }
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
        return exchange.getResponse().writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        return -100;
    }
}