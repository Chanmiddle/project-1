package com.nearbyaccommodation.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nearbyaccommodation.dto.AuthenticatedUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.OffsetDateTime;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class RbacInterceptor implements HandlerInterceptor {

    private final AuthContextResolver authContextResolver;
    private final ObjectMapper objectMapper;

    public RbacInterceptor(AuthContextResolver authContextResolver, ObjectMapper objectMapper) {
        this.authContextResolver = authContextResolver;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        AuthenticatedUser user = authContextResolver.resolve(request).orElse(null);
        if (user == null) {
            writeJson(response, HttpStatus.UNAUTHORIZED, "Authentication Required");
            return false;
        }

        if (request.getRequestURI().startsWith("/api/admin/") && !user.isAdmin()) {
            writeJson(response, HttpStatus.FORBIDDEN, "Access Denied");
            return false;
        }

        return true;
    }

    private void writeJson(HttpServletResponse response, HttpStatus status, String message) throws Exception {
        response.setStatus(status.value());
        response.setContentType("application/json");
        objectMapper.writeValue(response.getWriter(), Map.of(
                "timestamp", OffsetDateTime.now().toString(),
                "status", status.value(),
                "error", status.getReasonPhrase(),
                "message", message
        ));
    }
}
