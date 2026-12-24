package io.github.bernardusz.lms.util.authorization;

import io.github.bernardusz.lms.user.UserSecurity;

import java.util.Arrays;
import org.springframework.security.access.AccessDeniedException;

public class AuthorizationHelper {
    public static void requireAdminOrTeacher(UserSecurity userSecurity)  {
        if (!userSecurity.role().equals("ADMIN") && !userSecurity.role().equals("TEACHER")) {
            throw new AccessDeniedException("Only admins and teachers can access this resource");
        }
    }

    public static void requireAdmin(UserSecurity userSecurity)  {
        if (!userSecurity.role().equals("ADMIN")) {
            throw new AccessDeniedException("Only admins can access this resource");
        }
    }

    public static void requireRole(UserSecurity userSecurity, String... allowedRoles)  {
        if (!Arrays.asList(allowedRoles).contains(userSecurity.role())) {
            throw new AccessDeniedException("Access denied");
        }
    }
}