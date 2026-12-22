package io.github.bernardusz.lms.auth;

import io.github.bernardusz.lms.config.LmsProperties;
import io.github.bernardusz.lms.jooq.tables.records.UsersRecord;
import io.github.bernardusz.lms.user.UserSecurity;
import org.jooq.DSLContext;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import java.io.Serializable;
import java.util.*;
import java.util.stream.Collectors;

import static io.github.bernardusz.lms.jooq.tables.Users.USERS;

@Service
public class CustomOidcUserService extends OidcUserService {
    private final DSLContext dsl;
    private final Set<String> allowedDomains;
    private final Set<String> allowedEmails;
    private final Set<String> initialAdminEmails;

    public CustomOidcUserService(
        DSLContext dsl,
        LmsProperties lmsProperties
    ) {
        this.dsl = dsl;
        this.allowedDomains = normalizeSet(
            lmsProperties.auth().allowedEmailDomains()
        );
        this.allowedEmails = normalizeSet(
            lmsProperties.auth().allowedEmails()
        );
        this.initialAdminEmails = normalizeSet(
            lmsProperties.auth().initialAdminEmails()
        );
    }

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser oidcUser = super.loadUser(userRequest);
        if (oidcUser == null || oidcUser.getEmail() == null || oidcUser.getEmail().isBlank()) {
            throw new OAuth2AuthenticationException(
                new OAuth2Error("invalid_user_info"),
                "Google account email is missing"
            );
        }

        String email = oidcUser.getEmail().trim().toLowerCase(Locale.ROOT);
        if (!isEmailAllowed(email)) {
            throw new OAuth2AuthenticationException(
                new OAuth2Error("access_denied"),
                "Email is not permitted to access this LMS"
            );
        }

        UsersRecord userRecord = dsl.selectFrom(USERS)
            .where(USERS.EMAIL.eq(email))
            .fetchOne();

        if (userRecord == null) {
            String role = initialAdminEmails.contains(email) ? "ADMIN" : "STUDENT";
            String fullName = Optional.ofNullable(oidcUser.getFullName())
                .filter(s -> !s.isBlank())
                .orElse(email);

            userRecord = dsl.insertInto(USERS)
                .set(USERS.EMAIL, email)
                .set(USERS.FULL_NAME, fullName)
                .set(USERS.ROLE, role)
                .set(USERS.ACCOUNT_STATUS, "ACTIVE")
                .set(USERS.PROFILE_COMPLETED, false)
                .returning()
                .fetchOne();
        }

        if (userRecord == null) {
            throw new OAuth2AuthenticationException(
                new OAuth2Error("server_error"),
                "Failed to persist user profile"
            );
        }

        return new UserSecurity(
            userRecord.getId(),
            userRecord.getEmail(),
            userRecord.getFullName(),
            userRecord.getNisNip(),
            userRecord.getRole(),
            userRecord.getAccountStatus(),
            Boolean.TRUE.equals(userRecord.getProfileCompleted()),
            extractSerializableClaims(oidcUser)
        );
    }

    private boolean isEmailAllowed(String email) {
        if (allowedEmails.contains(email) || initialAdminEmails.contains(email)) {
            return true;
        }
        int atIndex = email.indexOf('@');
        if (atIndex < 0) {
            return false;
        }
        String domain = email.substring(atIndex + 1);
        return allowedDomains.contains(domain);
    }

    private static Set<String> normalizeSet(Collection<String> values) {
        if (values == null || values.isEmpty()) {
            return Set.of();
        }
        return values.stream()
            .filter(Objects::nonNull)
            .map(s -> s.trim().toLowerCase(Locale.ROOT))
            .filter(s -> !s.isEmpty())
            .collect(Collectors.toUnmodifiableSet());
    }

    private Map<String, Object> extractSerializableClaims(OidcUser oidcUser) {
        Map<String, Object> safeClaims = new LinkedHashMap<>();
        if (oidcUser == null || oidcUser.getClaims() == null) {
            return safeClaims;
        }
        oidcUser.getClaims().forEach((key, value) -> {
            if (key != null && value instanceof Serializable) {
                safeClaims.put(key, value);
            }
        });
        return Map.copyOf(safeClaims);
    }
}
