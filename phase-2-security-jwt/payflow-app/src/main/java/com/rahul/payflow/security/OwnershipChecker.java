package com.rahul.payflow.security;

import com.rahul.payflow.entity.User;
import com.rahul.payflow.entity.Wallet;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class OwnershipChecker {

    public void checkOwner(Wallet wallet) {
        checkOwner(wallet.getUser());
    }

    public void checkOwner(User user) {
        if (!isOwner(user)) {
            throw new AccessDeniedException("This is not yours");
        }
    }

    public void checkOwnerOrAdmin(User user) {
        if (!isOwner(user) && !isAdmin()) {
            throw new AccessDeniedException("This is not yours");
        }
    }

    private boolean isOwner(User user) {
        return user.getEmail().equals(currentUser().getName());
    }

    private boolean isAdmin() {
        return currentUser().getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }

    private Authentication currentUser() {
        return SecurityContextHolder.getContext().getAuthentication();
    }
}