package io.github.bernardusz.lms.classroom.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record ClassroomCreation(
    @Size(max = 150, message = "Classroom name cannot exceed 150 characters")
    String name,

    @org.hibernate.validator.constraints.UUID(message = "The wali kelas id must be a UUID")
    UUID waliKelasUserId,

    @NotNull(message = "Grade level cannot be null")
    Integer gradeLevel,


    Boolean hibernated
) {
    public ClassroomCreation {
        if (hibernated == null) {
            hibernated = false;
        }
    }
}
