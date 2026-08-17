package com.mealmind.backend.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class ProtectedEndpointTestController {

    @GetMapping("/api/v1/test/protected")
    String protectedEndpoint(Authentication authentication) {
        return authentication.getPrincipal().toString();
    }
}
