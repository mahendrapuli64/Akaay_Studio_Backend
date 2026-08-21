package com.studio.ASP.controller;

import com.studio.ASP.security.customer.CustomerJwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/customer")
@RequiredArgsConstructor
public class CustomerSessionController {

    private final CustomerJwtService customerJwtService;

    @PostMapping("/session")
    public ResponseEntity<?> createCustomerSession() {

        String token =
                customerJwtService
                        .generateCustomerToken();

        return ResponseEntity.ok(
                Map.of(
                        "token", token
                )
        );
    }
}