package io.github.bernardusz.lms.auth;

import io.github.bernardusz.lms.user.UserSecurity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String login(@AuthenticationPrincipal UserSecurity userSecurity) {
        if (userSecurity != null) {
            return "redirect:/post-login";
        }
        return "login";
    }
}
