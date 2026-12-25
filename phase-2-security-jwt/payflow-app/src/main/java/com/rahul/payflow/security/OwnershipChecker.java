package com.rahul.payflow.security;

import com.rahul.payflow.entity.Wallet;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class OwnershipChecker {

    public void checkOwner(Wallet wallet) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        if (!wallet.getUser().getEmail().equals(email)) {
            throw new AccessDeniedException("This wallet is not yours");
        }
    }
}