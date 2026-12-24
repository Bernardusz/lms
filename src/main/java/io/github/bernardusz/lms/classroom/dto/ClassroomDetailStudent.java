package io.github.bernardusz.lms.classroom.dto;

import java.util.UUID;

public record ClassroomDetailStudent(
    UUID id,
    String name,
    Integer gradeLevel,
    UUID waliKelasUserId,
    Boolean hibernated,
    String waliKelasName
) {
}
