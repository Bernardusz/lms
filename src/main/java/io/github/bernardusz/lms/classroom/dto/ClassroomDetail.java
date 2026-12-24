package io.github.bernardusz.lms.classroom.dto;

import java.util.UUID;

public record ClassroomDetail(
    UUID id,
    String name,
    String joinCode,
    Integer gradeLevel,
    UUID waliKelasUserId,
    String waliKelasName,
    Boolean hibernated
) {
}
