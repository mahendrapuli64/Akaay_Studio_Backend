package com.studio.ASP.serviceImpl;

import com.studio.ASP.entity.AdminUser;
import com.studio.ASP.model.AdminLoginRequest;
import com.studio.ASP.model.AdminLoginResponse;
import com.studio.ASP.repository.AdminUserRepository;
import com.studio.ASP.security.admin.AdminJwtService;

import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminAuthService {

    private final AdminUserRepository
            adminUserRepository;

    private final PasswordEncoder
            passwordEncoder;

    private final AdminJwtService
            adminJwtService;


    public AdminLoginResponse login(
            AdminLoginRequest request
    ) {

        /*
         * Find user
         */
        AdminUser user =
                adminUserRepository
                        .findByUsername(
                                request.getUserName()
                        )
                        .orElse(null);


        if (user == null) {

            return new AdminLoginResponse(
                    401,
                    "Invalid username or password",
                    null
            );
        }


        /*
         * Check user status
         */
        if (
                user.getStatus() == null
                        ||
                        user.getStatus() != 1
        ) {

            return new AdminLoginResponse(
                    403,
                    "Admin account is inactive",
                    null
            );
        }


        /*
         * Check BCrypt password
         */
        if (
                !passwordEncoder.matches(
                        request.getPassword(),
                        user.getPassword()
                )
        ) {

            return new AdminLoginResponse(
                    401,
                    "Invalid username or password",
                    null
            );
        }


        /*
         * Generate ADMIN JWT
         */
        String token =
                adminJwtService
                        .generateAdminToken(

                                user.getId(),

                                user.getUsername()
                        );


        return new AdminLoginResponse(
                200,
                "Admin login successful",
                token
        );
    }
}