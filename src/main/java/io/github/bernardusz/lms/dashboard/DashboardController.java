package io.github.bernardusz.lms.dashboard;

import io.github.bernardusz.lms.user.UserSecurity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    @GetMapping("/dashboard/admins")
    public String getAdminDashboard() {
        return "dashboard/admin";
    }

    @GetMapping("/dashboard/teachers")
    public String getTeacherDashboard() {
        return "dashboard/teacher";
    }

    @GetMapping("/dashboard/students")
    public String getStudentDashboard() {
        return "dashboard/student";
    }

    @GetMapping
    public String getDashboard(@AuthenticationPrincipal UserSecurity userSecurity){
        return switch (userSecurity.role()) {
            case "ADMIN" -> "redirect:/dashboard/admins";
            case "TEACHER" -> "redirect:/dashboard/teachers";
            default -> "redirect:/dashboard/students";
        };
    }
}
