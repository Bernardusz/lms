package io.github.bernardusz.lms.classroom.dto;

import java.util.UUID;

public record ClassroomRequest(
    UUID id,
    String name,
    Integer gradeLevel,
    UUID waliKelasUserId,
    String waliKelasName
) {
}
