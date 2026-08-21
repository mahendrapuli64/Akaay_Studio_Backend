package com.studio.ASP.security.admin;

import com.studio.ASP.entity.AdminUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

public class AdminUserDetails  implements UserDetails {

    @Autowired
    private AdminUser adminUser;

    @Autowired
    private  Collection<? extends GrantedAuthority> authorities;

    public AdminUserDetails(
            AdminUser adminUser,
            Collection<? extends GrantedAuthority>
                    authorities
    ) {
        this.adminUser = adminUser;
        this.authorities = authorities;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {

        return adminUser.getPassword();
    }

    @Override
    public String getUsername() {

        return adminUser.getUsername();
    }

    @Override
    public boolean isAccountNonExpired() {

        return true;
    }

    @Override
    public boolean isAccountNonLocked() {

        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {

        return true;
    }

    @Override
    public boolean isEnabled() {

        return adminUser.getStatus() == 1;
    }

    public Long getUserId() {

        return adminUser.getId();
    }
}
