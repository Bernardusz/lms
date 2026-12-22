package io.github.bernardusz.lms.auth;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String login(@AuthenticationPrincipal OidcUser oidcUser) {
        if (oidcUser != null) {
            return "redirect:/post-login";
        }
        // Spring Security will handle OAuth redirect for unauthenticated users
        return null;
    }
}
