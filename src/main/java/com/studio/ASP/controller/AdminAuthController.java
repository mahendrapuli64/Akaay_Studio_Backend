package com.studio.ASP.controller;

import com.studio.ASP.entity.AdminUser;
import com.studio.ASP.repository.AdminUserRepository;
import com.studio.ASP.security.admin.AdminJwtService;
import com.studio.ASP.serviceImpl.AdminAuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
public class AdminAuthController {

    @Autowired
    private AdminAuthService adminAuthService;

    @Autowired
    private AdminUserRepository adminUserRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AdminJwtService jwtService;

    public String login(
            String username,
            String password
    ) {

        AdminUser user =
                adminUserRepository
                        .findByUsername(username)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Invalid username or password"
                                )
                        );

        if (user.getStatus() != 1) {
            throw new RuntimeException(
                    "Admin account is disabled"
            );
        }

        if (!passwordEncoder.matches(
                password,
                user.getPassword()
        )) {
            throw new RuntimeException(
                    "Invalid username or password"
            );
        }

        return jwtService.generateAdminToken(
                user.getId(),
                user.getUsername()
        );
    }
}
