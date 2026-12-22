package io.github.bernardusz.lms.auth;

import io.github.bernardusz.lms.user.UserSecurity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PostLoginController {

    @GetMapping("/post-login")
    public String postLogin(@AuthenticationPrincipal OidcUser oidcUser) {
        if (!(oidcUser instanceof UserSecurity userSecurity)) {
            return "redirect:/login";
        }

        if (!userSecurity.profileCompleted()) {
            return "redirect:/onboarding/profile";
        }

        return switch (userSecurity.role()) {
            case "ADMIN" -> "redirect:/dashboard/admins";
            case "TEACHER" -> "redirect:/dashboard/teachers";
            default -> "redirect:/dashboard/students";
        };
    }
}
