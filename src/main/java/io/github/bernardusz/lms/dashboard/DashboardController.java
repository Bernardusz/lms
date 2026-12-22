package io.github.bernardusz.lms.dashboard;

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
}
