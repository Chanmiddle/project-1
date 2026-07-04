package com.nearbyaccommodation.security;

import com.nearbyaccommodation.dto.AuthenticatedUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class AuthContextResolver {

    public static final String CURRENT_USER_ATTRIBUTE = "currentAuthenticatedUser";

    private final JwtService jwtService;

    public AuthContextResolver(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    public Optional<AuthenticatedUser> resolve(HttpServletRequest request) {
        Object requestUser = request.getAttribute(CURRENT_USER_ATTRIBUTE);
        if (requestUser instanceof AuthenticatedUser user) {
            return Optional.of(user);
        }

        HttpSession session = request.getSession(false);
        if (session != null) {
            Object sessionUser = session.getAttribute(SessionKeys.AUTHENTICATED_USER);
            if (sessionUser instanceof AuthenticatedUser user) {
                request.setAttribute(CURRENT_USER_ATTRIBUTE, user);
                return Optional.of(user);
            }
        }

        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            Optional<AuthenticatedUser> user = jwtService.verify(authorization.substring(7).trim());
            user.ifPresent(value -> request.setAttribute(CURRENT_USER_ATTRIBUTE, value));
            return user;
        }

        return Optional.empty();
    }
}
