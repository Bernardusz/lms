package io.github.bernardusz.lms.user;

import io.github.bernardusz.lms.jooq.tables.records.UsersRecord;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.OidcUserInfo;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record UserSecurity(
    UsersRecord user,
    OidcUser oidcUser
) implements OidcUser {

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if ("HIBERNATED".equals(user.getAccountStatus())) {
            return List.of();
        }
        return List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole()));
    }

    public UUID userId() {
        return user.getId();
    }

    public String role() {
        return user.getRole();
    }

    public boolean profileCompleted() {
        return Boolean.TRUE.equals(user.getProfileCompleted());
    }

    @Override
    public Map<String, Object> getAttributes() {
        return oidcUser.getAttributes();
    }

    @Override
    public Map<String, Object> getClaims() {
        return oidcUser.getClaims();
    }

    @Override
    public OidcUserInfo getUserInfo() {
        return oidcUser.getUserInfo();
    }

    @Override
    public OidcIdToken getIdToken() {
        return oidcUser.getIdToken();
    }

    @Override
    public String getName() {
        return user.getEmail();
    }
}