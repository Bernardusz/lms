package io.github.bernardusz.lms.auth;

import io.github.bernardusz.lms.jooq.tables.records.UsersRecord;
import io.github.bernardusz.lms.user.UserRepository;
import io.github.bernardusz.lms.user.UserSecurity;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jooq.DSLContext;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

import static io.github.bernardusz.lms.jooq.tables.Users.USERS;

@Component
public class ProfileCompletionFilter extends OncePerRequestFilter {

    private final DSLContext dsl;

    public ProfileCompletionFilter(DSLContext dsl) {
        this.dsl = dsl;
    }

    @Override
    protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain
    ) throws ServletException, IOException {
        String path = request.getRequestURI();

        // Skip filter for public paths and onboarding/post-login
        if (isPublicPath(path)) {
            filterChain.doFilter(request, response);
            return;
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getPrincipal() instanceof UserSecurity userSecurity) {
            // Reload from database to get current profile_completed status
            UsersRecord freshUserRecord = dsl.selectFrom(USERS)
                .where(USERS.EMAIL.eq(userSecurity.email()))
                .fetchOne();

            if (freshUserRecord != null && !Boolean.TRUE.equals(freshUserRecord.getProfileCompleted()) && !path.startsWith("/onboarding")) {
                response.sendRedirect("/onboarding/profile");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private boolean isPublicPath(String path) {
        return path.equals("/login") ||
               path.equals("/error") ||
               path.startsWith("/css/") ||
               path.startsWith("/js/") ||
               path.startsWith("/images/") ||
               path.startsWith("/oauth2/") ||
               path.startsWith("/onboarding/") ||
               path.equals("/post-login");
    }
}
