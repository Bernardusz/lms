package io.github.bernardusz.lms.user;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.OidcUserInfo;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record UserSecurity(
    UUID userId,
    String email,
    String fullName,
    String nisNip,
    String role,
    String accountStatus,
    boolean profileCompleted,
    Map<String, Object> claims
) implements OidcUser, Serializable {

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if ("HIBERNATED".equals(accountStatus)) {
            return List.of();
        }
        return List.of(new SimpleGrantedAuthority("ROLE_" + role));
    }

    @Override
    public Map<String, Object> getAttributes() {
        return claims;
    }

    @Override
    public Map<String, Object> getClaims() {
        return claims;
    }

    @Override
    public OidcUserInfo getUserInfo() {
        return null;
    }

    @Override
    public OidcIdToken getIdToken() {
        return null;
    }

    @Override
    public String getName() {
        return email;
    }
}