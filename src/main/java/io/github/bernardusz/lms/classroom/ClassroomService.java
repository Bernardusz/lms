package io.github.bernardusz.lms.classroom;

import io.github.bernardusz.lms.classroom.dto.*;
import io.github.bernardusz.lms.jooq.tables.records.ClassroomsRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.List;
import java.util.UUID;

import static io.github.bernardusz.lms.jooq.tables.Classrooms.CLASSROOMS;

@Service
public class ClassroomService {
    private final ClassroomRepository classroomRepository;
    private final SecureRandom secureRandom;

    private static final String CHARACTERS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int JOIN_CODE_LENGTH = 10;
    private static final int MAX_RETRIES = 10;

    public ClassroomService(ClassroomRepository classroomRepository) {
        this.classroomRepository = classroomRepository;
        this.secureRandom = new SecureRandom();
    }

    /**
     * Generates a unique 6-character alphanumeric join code.
     * Retries up to MAX_RETRIES times if a collision occurs.
     */
    public String generateUniqueJoinCode() {
        for (int i = 0; i < MAX_RETRIES; i++) {
            String code = generateJoinCode();
            if (!classroomRepository.joinCodeExists(code)) {
                return code;
            }
        }
        throw new IllegalStateException("Failed to generate unique join code after " + MAX_RETRIES + " attempts");
    }

    private String generateJoinCode() {
        StringBuilder code = new StringBuilder(JOIN_CODE_LENGTH);
        for (int i = 0; i < JOIN_CODE_LENGTH; i++) {
            code.append(CHARACTERS.charAt(secureRandom.nextInt(CHARACTERS.length())));
        }
        return code.toString();
    }

    @Transactional
    public ClassroomsRecord createClassroom(
        ClassroomCreation classroomCreation
    ){
        return classroomRepository.createClassroom(
            classroomCreation,
            generateUniqueJoinCode()
        );
    }

    @Transactional(readOnly = true)
    public List<ClassroomRequest> searchClassroom(
        String searchQuery,
        Integer gradeLevel,
        Boolean hibernated,
        UUID userId,
        String userRole
    ){
        return classroomRepository.searchClassrooms(
            searchQuery,
            gradeLevel,
            hibernated,
            userId,
            userRole
        );
    }

    @Transactional(readOnly = true)
    public ClassroomDetail getClassroomById(
        UUID classroomId,
        UUID userId,
        String userRole
    ){
        if ("STUDENT".equals(userRole)) {
            ClassroomDetailStudent studentDetail = classroomRepository.getClassroomByIdStudent(
                classroomId,
                userId,
                userRole
            );
            return new ClassroomDetail(
                studentDetail.id(),
                studentDetail.name(),
                null, // join_code not exposed to students
                studentDetail.gradeLevel(),
                studentDetail.waliKelasUserId(),
                studentDetail.waliKelasName(),
                studentDetail.hibernated()
            );
        }
        return classroomRepository.getClassroomById(classroomId, userId, userRole);
    }

    @Transactional
    public ClassroomsRecord updateClassroom(
        UUID classroomUUID,
        ClassroomUpdate classroomUpdate
    ){
        return classroomRepository.updateClassroom(
            classroomUUID,
            classroomUpdate
        );
    }

    @Transactional
    public boolean deleteClassroom(
        UUID classroomUUID
    ){
        int deletedClassroom = classroomRepository.deleteClassroom(
            classroomUUID
        );

        if (deletedClassroom > 1){
            return true;
        }

        return false;
    }
}