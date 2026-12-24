package io.github.bernardusz.lms.user;

import io.github.bernardusz.lms.jooq.tables.records.UsersRecord;
import io.github.bernardusz.lms.user.dto.ProfileForm;
import org.jooq.DSLContext;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import static io.github.bernardusz.lms.jooq.tables.Users.USERS;

@Controller
@RequestMapping("/onboarding")
public class OnboardingController {

    private final UserRepository userRepository;
    private final DSLContext dsl;

    public OnboardingController(UserRepository userRepository, DSLContext dsl) {
        this.userRepository = userRepository;
        this.dsl = dsl;
    }

    @GetMapping("/profile")
    public String showProfileForm(Model model, @AuthenticationPrincipal OidcUser oidcUser) {
        if (!(oidcUser instanceof UserSecurity userSecurity)) {
            return "redirect:/login";
        }

        if (userSecurity.profileCompleted()) {
            return "redirect:/post-login";
        }

        model.addAttribute("profileForm", new ProfileForm("", ""));
        return "onboarding/profile";
    }

    @PostMapping("/profile")
    public String submitProfileForm(
        ProfileForm profileForm,
        BindingResult bindingResult,
        Model model,
        @AuthenticationPrincipal OidcUser oidcUser
    ) {
        if (!(oidcUser instanceof UserSecurity userSecurity)) {
            return "redirect:/login";
        }

        if (userSecurity.profileCompleted()) {
            return "redirect:/post-login";
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("profileForm", profileForm);
            return "onboarding/profile";
        }

        userRepository.updateProfile(
            userSecurity.email(),
            profileForm.fullName(),
            profileForm.nisNip()
        );

        // Reload user from database and update security context
        UsersRecord freshUserRecord = dsl.selectFrom(USERS)
            .where(USERS.EMAIL.eq(userSecurity.email()))
            .fetchOne();

        if (freshUserRecord != null) {
            UserSecurity updatedUserSecurity = new UserSecurity(
                freshUserRecord.getId(),
                freshUserRecord.getEmail(),
                freshUserRecord.getFullName(),
                freshUserRecord.getNisNip(),
                freshUserRecord.getRole(),
                freshUserRecord.getAccountStatus(),
                Boolean.TRUE.equals(freshUserRecord.getProfileCompleted()),
                userSecurity.claims()
            );
            SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                    updatedUserSecurity,
                    null,
                    updatedUserSecurity.getAuthorities()
                )
            );
        }

        return "redirect:/post-login";
    }
}
