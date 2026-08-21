package com.studio.ASP.security.admin;

import com.studio.ASP.entity.AdminPermission;
import com.studio.ASP.entity.AdminRole;
import com.studio.ASP.entity.AdminUser;
import com.studio.ASP.repository.AdminUserRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Component
public class AdminJwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private AdminJwtService jwtService;

    @Autowired
    private AdminUserRepository adminUserRepository;

    @Override
    protected boolean shouldNotFilter(
            HttpServletRequest request
    ) {

        String path = request.getServletPath();

        return path.startsWith("/customer/");
    }

    /*
     * Authorization header format:
     *
     * Bearer eyJhbGciOiJIUzI1Ni...
     */
    private static final Pattern BEARER_PATTERN =
            Pattern.compile("^Bearer\\s+[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+$");

    /*
     * Basic suspicious URL characters.
     *
     * This is NOT a replacement for proper validation.
     */
    private static final Pattern SUSPICIOUS_INPUT =
            Pattern.compile(
                    ".*(<script|javascript:|<iframe|\\.\\./|%3C|%3E|union\\s+select).*",
                    Pattern.CASE_INSENSITIVE
            );

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        /*
         * 1. Validate HTTP method
         */
        String method = request.getMethod();

        if (!isAllowedMethod(method)) {

            sendError(
                    response,
                    HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                    "HTTP method not allowed"
            );

            return;
        }

        /*
         * 2. Validate request URI
         */
        String requestUri = request.getRequestURI();

        if (containsSuspiciousInput(requestUri)) {

            sendError(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid request"
            );

            return;
        }

        /*
         * 3. Validate query parameters
         */
        String queryString =
                request.getQueryString();

        if (queryString != null &&
                containsSuspiciousInput(queryString)) {

            sendError(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid request parameters"
            );

            return;
        }

        /*
         * 4. Get Authorization header
         */
        String authHeader =
                request.getHeader("Authorization");

        /*
         * No JWT
         *
         * Don't immediately return 401 here because
         * Spring Security will decide whether this
         * endpoint requires authentication.
         */
        if (authHeader == null ||
                authHeader.isBlank()) {

            filterChain.doFilter(
                    request,
                    response
            );

            return;
        }

        /*
         * 5. Authorization header must start with Bearer
         */
        if (!authHeader.startsWith("Bearer ")) {

            sendError(
                    response,
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Invalid authorization header"
            );

            return;
        }

        /*
         * 6. Validate JWT structure
         */
        if (!BEARER_PATTERN.matcher(authHeader).matches()) {

            sendError(
                    response,
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Invalid token format"
            );

            return;
        }

        /*
         * 7. Extract JWT
         */
        String token =
                authHeader.substring(7).trim();

        /*
         * 8. Validate JWT signature + expiration
         */
        if (!jwtService.isTokenValid(token)) {

            sendError(
                    response,
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Invalid or expired token"
            );

            return;
        }

        try {

            /*
             * 9. Extract user ID from JWT
             */
            Long userId =
                    jwtService.extractUserId(token);

            if (userId == null || userId <= 0) {

                sendError(
                        response,
                        HttpServletResponse.SC_UNAUTHORIZED,
                        "Invalid user"
                );

                return;
            }

            /*
             * 10. Load admin from database
             */
            AdminUser user =
                    adminUserRepository
                            .findById(userId)
                            .orElse(null);

            if (user == null) {

                sendError(
                        response,
                        HttpServletResponse.SC_UNAUTHORIZED,
                        "User not found"
                );

                return;
            }

            /*
             * 11. Check account status
             */
            if (user.getStatus() != 1) {

                sendError(
                        response,
                        HttpServletResponse.SC_FORBIDDEN,
                        "User account is disabled"
                );

                return;
            }

            /*
             * 12. Get permissions and roles
             */
            List<GrantedAuthority> authorities =
                    getAuthorities(user);

            /*
             * 13. Create Spring Security user
             */
            AdminUserDetails userDetails =
                    new AdminUserDetails(
                            user,
                            authorities
                    );

            /*
             * 14. Create authentication
             */
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            authorities
                    );

            /*
             * 15. Store authentication
             */
            SecurityContextHolder
                    .getContext()
                    .setAuthentication(
                            authentication
                    );

            /*
             * 16. Continue request
             */
            filterChain.doFilter(
                    request,
                    response
            );

        } catch (Exception e) {

            /*
             * Never expose internal exception details
             * to the client.
             */
            SecurityContextHolder
                    .clearContext();

            sendError(
                    response,
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Unauthorized request"
            );
        }
    }

    /**
     * Get roles + permissions from database.
     */
    private List<GrantedAuthority> getAuthorities(
            AdminUser user
    ) {

        List<GrantedAuthority> authorities =
                new ArrayList<>();

        if (user.getRoles() == null) {
            return authorities;
        }

        for (AdminRole role : user.getRoles()) {

            if (role == null) {
                continue;
            }

            /*
             * Role
             */
            if (role.getRoleName() != null &&
                    !role.getRoleName().isBlank()) {

                authorities.add(
                        new SimpleGrantedAuthority(
                                "ROLE_" +
                                        role.getRoleName()
                        )
                );
            }

            /*
             * Permissions
             */
            if (role.getPermissions() == null) {
                continue;
            }

            for (
                    AdminPermission permission :
                    role.getPermissions()
            ) {

                if (permission == null) {
                    continue;
                }

                if (permission.getPermissionName() != null &&
                        !permission.getPermissionName().isBlank()) {

                    authorities.add(
                            new SimpleGrantedAuthority(
                                    permission
                                            .getPermissionName()
                            )
                    );
                }
            }
        }

        return authorities;
    }

    /**
     * Allowed HTTP methods.
     */
    private boolean isAllowedMethod(
            String method
    ) {

        return HttpMethod.GET.matches(method)
                || HttpMethod.POST.matches(method);
    }

    /**
     * Detect obviously malicious URL/query input.
     *
     * This should NOT be used as your main
     * input-validation mechanism.
     */
    private boolean containsSuspiciousInput(
            String value
    ) {

        if (value == null || value.isBlank()) {
            return false;
        }

        return SUSPICIOUS_INPUT
                .matcher(value)
                .matches();
    }

    /**
     * Send a safe error response.
     */
    private void sendError(
            HttpServletResponse response,
            int status,
            String message
    ) throws IOException {

        response.setStatus(status);
        response.setContentType(
                "application/json"
        );

        response.getWriter().write(
                "{\"statusCode\":" +
                        status +
                        ",\"message\":\"" +
                        message +
                        "\"}"
        );
    }
}