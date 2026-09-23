package com.example.demo.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtValidator jwtValidator;

    public JwtAuthFilter(JwtValidator jwtValidator) {
        this.jwtValidator = jwtValidator;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();

        // Allow public authentication endpoints and pre-flight CORS OPTIONS requests
        if (path.startsWith("/auth/") || path.startsWith("/actuator/") || "OPTIONS".equalsIgnoreCase(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        // Check Authorization header for protected routes (/meters/**, /usage/**, /alerts/**)
        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            writeErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED,
                    "Unauthorized: Missing or invalid Authorization header. A valid Bearer token is required.");
            return;
        }

        String token = authHeader.substring(7).trim();

        if (!jwtValidator.validateToken(token)) {
            writeErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED,
                    "Unauthorized: Invalid or expired JWT token.");
            return;
        }

        String username = jwtValidator.extractUsername(token);
        String role = jwtValidator.extractRole(token);

        // Role-Based Authorization Enforcement
        String method = request.getMethod();

        // Rule 1: Only ADMIN can delete smart meters
        if ("DELETE".equalsIgnoreCase(method) && path.startsWith("/meters/")) {
            if (!"ADMIN".equalsIgnoreCase(role)) {
                writeErrorResponse(response, HttpServletResponse.SC_FORBIDDEN,
                        "Forbidden: ADMIN role required to delete smart meters. Current role: " + role);
                return;
            }
        }

        // Rule 2: Only ADMIN can register new smart meters
        if ("POST".equalsIgnoreCase(method) && "/meters".equalsIgnoreCase(path)) {
            if (!"ADMIN".equalsIgnoreCase(role)) {
                writeErrorResponse(response, HttpServletResponse.SC_FORBIDDEN,
                        "Forbidden: ADMIN role required to register smart meters. Current role: " + role);
                return;
            }
        }

        // Rule 3: Only ADMIN can resolve alerts
        if ("PUT".equalsIgnoreCase(method) && path.matches("/alerts/\\d+/resolve")) {
            if (!"ADMIN".equalsIgnoreCase(role)) {
                writeErrorResponse(response, HttpServletResponse.SC_FORBIDDEN,
                        "Forbidden: ADMIN role required to resolve system alerts. Current role: " + role);
                return;
            }
        }

        // Token is valid and role permissions verified - continue filter chain
        filterChain.doFilter(request, response);
    }

    private void writeErrorResponse(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        String json = String.format("{\"status\":%d,\"error\":\"%s\"}", status, message);
        response.getWriter().write(json);
    }
}
