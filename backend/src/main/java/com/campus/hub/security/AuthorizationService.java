package com.campus.hub.security;

import com.campus.hub.entity.User;
import com.campus.hub.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class AuthorizationService {
    private final UserRepository users;

    public AuthorizationService(UserRepository users) {
        this.users = users;
    }

    public User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) throw new AccessDeniedException("Authentication required");
        return users.findByEmail(auth.getName()).orElseThrow(() -> new AccessDeniedException("User not found"));
    }

    public User requireRole(String role) {
        User user = currentUser();
        if (user.getRole() == null || !user.getRole().name().equals(role)) throw new AccessDeniedException("Insufficient permissions");
        return user;
    }

    public User requireSelfOrAdmin(Long userId) {
        User user = currentUser();
        if (!AccessPolicy.canAccessUser(user.getId(), userId, user.getRole().name()))
            throw new AccessDeniedException("Access denied");
        return user;
    }

    public User requireAdmin() { return requireRole("ADMIN"); }
}
