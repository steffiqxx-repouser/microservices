package com.example.userregistration.resource;

import java.util.List;
import java.util.Map;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController {

    @GetMapping("/api/users/me")
    Map<String, Object> me(@AuthenticationPrincipal Jwt jwt) {
        List<String> roles = jwt.getClaimAsStringList("roles");
        return Map.of("username", jwt.getSubject(), "roles", roles);
    }

    @GetMapping("/api/admin/dashboard")
    Map<String, String> admin() {
        return Map.of("message", "Welcome, admin");
    }
}
