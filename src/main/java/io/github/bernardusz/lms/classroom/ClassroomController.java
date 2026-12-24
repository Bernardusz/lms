package io.github.bernardusz.lms.classroom;

import io.github.bernardusz.lms.classroom.dto.ClassroomCreation;
import io.github.bernardusz.lms.classroom.dto.ClassroomUpdate;
import io.github.bernardusz.lms.user.UserSecurity;
import io.github.bernardusz.lms.util.authorization.AuthorizationHelper;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Controller
@RequestMapping("/classrooms")
public class ClassroomController {
    private final ClassroomService classroomService;
    public ClassroomController(ClassroomService classroomService){
        this.classroomService = classroomService;
    }

    @GetMapping("/creation")
    public String getClassroomCreation(
        @AuthenticationPrincipal UserSecurity userSecurity
    ) {
        AuthorizationHelper.requireAdminOrTeacher(userSecurity);
        return "classrooms/creation";
    }

    @PostMapping("/creation")
    public String classroomCreation(
        @AuthenticationPrincipal UserSecurity userSecurity,
        @ModelAttribute ClassroomCreation classroomCreation
    ){
        AuthorizationHelper.requireAdminOrTeacher(userSecurity);
        UUID classroomUUID = classroomService.createClassroom(classroomCreation).getId();
        return "redirect:/classrooms/" + classroomUUID;
    }

    @GetMapping
    public String listClassrooms(
        @RequestParam(required = false) String searchQuery,
        @RequestParam(required = false) Integer gradeLevel,
        @RequestParam(required = false) Boolean hibernated,
        @AuthenticationPrincipal UserSecurity userSecurity,
        Model model
    ) {
        model.addAttribute("classrooms", classroomService.searchClassroom(
            searchQuery, gradeLevel, hibernated,
            userSecurity.userId(),
            userSecurity.role()
        ));
        return "classrooms/list";
    }

    @GetMapping("/{classroomId}")
    public String getClassroom(
        @PathVariable UUID classroomId,
        @AuthenticationPrincipal UserSecurity userSecurity,
        Model model
    ) {
        model.addAttribute("classroom", classroomService.getClassroomById(
            classroomId,
            userSecurity.userId(),
            userSecurity.role()
        ));
        return "classrooms/detail";
    }

    @GetMapping("/{classroomId}/update")
    public String getUpdateClassroom(
        @PathVariable UUID classroomId,
        @AuthenticationPrincipal UserSecurity userSecurity,
        Model model
    ){
        AuthorizationHelper.requireAdmin(userSecurity);
        model.addAttribute("classroom", classroomService.getClassroomById(
            classroomId, userSecurity.userId(), userSecurity.role()
        ));

        return "classrooms/update";
    }

    @PutMapping("/{classroomId}")
    public String updateClassroom(
        @PathVariable UUID classroomUUID,
        @AuthenticationPrincipal UserSecurity userSecurity,
        @ModelAttribute ClassroomUpdate classroomUpdate
    ){
        AuthorizationHelper.requireAdmin(userSecurity);
        classroomService.updateClassroom(
            classroomUUID, classroomUpdate
        );

        return "redirect:/classrooms/" + classroomUUID;
    }

    @DeleteMapping("/{classroomId}")
    public String deleteClassroom(
        @PathVariable UUID classroomUUID,
        @AuthenticationPrincipal UserSecurity userSecurity
    ){
        AuthorizationHelper.requireAdmin(userSecurity);
        classroomService.deleteClassroom(classroomUUID);
        return "redirect:/classrooms";
    }
}
