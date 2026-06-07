package com.cropdeal.farmer.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
public class TestAuthController {

    @GetMapping("/auth-check")
    public String checkAuthentication() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return "NOT AUTHENTICATED - Security is NOT working!";
        }
        
        return "AUTHENTICATED - User: " + auth.getName() + ", Authorities: " + auth.getAuthorities();
    }
    
    @GetMapping("/public")
    public String publicEndpoint() {
        return "This is a public endpoint (should work without auth)";
    }
    
    @GetMapping("/protected")
    public String protectedEndpoint() {
        return "This is a protected endpoint (should require auth)";
    }
}