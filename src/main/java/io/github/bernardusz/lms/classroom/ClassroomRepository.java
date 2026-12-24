package io.github.bernardusz.lms.classroom;

import io.github.bernardusz.lms.classroom.dto.*;
import io.github.bernardusz.lms.jooq.tables.records.ClassroomsRecord;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

import static org.jooq.impl.DSL.noCondition;

import java.util.List;
import java.util.UUID;

import static io.github.bernardusz.lms.jooq.tables.Classrooms.CLASSROOMS;
import static io.github.bernardusz.lms.jooq.tables.ClassroomMemberships.CLASSROOM_MEMBERSHIPS;
import static io.github.bernardusz.lms.jooq.tables.Users.USERS;

@Repository
public class ClassroomRepository {
    private final DSLContext dsl;

    public ClassroomRepository (DSLContext dsl){
        this.dsl = dsl;
    }

    public ClassroomsRecord createClassroom(
        ClassroomCreation classroomCreation,
        String joinCode
    ){
        ClassroomsRecord record = dsl.insertInto(CLASSROOMS)
            .set(CLASSROOMS.NAME, classroomCreation.name())
            .set(CLASSROOMS.JOIN_CODE, joinCode)
            .set(CLASSROOMS.WALI_KELAS_USER_ID, classroomCreation.waliKelasUserId())
            .set(CLASSROOMS.GRADE_LEVEL, classroomCreation.gradeLevel())
            .set(CLASSROOMS.HIBERNATED, classroomCreation.hibernated())
            .onConflict(CLASSROOMS.NAME, CLASSROOMS.JOIN_CODE)
            .doNothing()
            .returning()
            .fetchOne();

        // If insert did nothing (conflict), fetch existing record
        if (record == null) {
            record = dsl.selectFrom(CLASSROOMS)
                .where(CLASSROOMS.NAME.eq(classroomCreation.name()))
                .and(CLASSROOMS.JOIN_CODE.eq(joinCode))
                .fetchOne();
        }

        return record;
    }

    public List<ClassroomRequest> searchClassrooms(
        String searchQuery,
        Integer gradeLevel,
        Boolean hibernated,
        UUID userId,
        String userRole
    ) {
        return dsl.select(
                CLASSROOMS.ID,
                CLASSROOMS.NAME,
                CLASSROOMS.GRADE_LEVEL,
                CLASSROOMS.WALI_KELAS_USER_ID
            )
            .from(CLASSROOMS)
            .join(USERS).on(USERS.ID.eq(CLASSROOMS.WALI_KELAS_USER_ID))
            .where(
                buildAccessCondition(userId, userRole)
            )
            .and(
                (searchQuery != null && !searchQuery.isBlank())
                    ? CLASSROOMS.NAME.likeIgnoreCase("%" + searchQuery + "%")
                    : noCondition()
            )
            .and(
                gradeLevel != null
                    ? CLASSROOMS.GRADE_LEVEL.eq(gradeLevel)
                    : noCondition()
            )
            .and(
                hibernated != null
                    ? CLASSROOMS.HIBERNATED.eq(hibernated)
                    : noCondition()
            ).fetch()
            .map(record -> new ClassroomRequest(
                record.get(CLASSROOMS.ID),
                record.get(CLASSROOMS.NAME),
                record.get(CLASSROOMS.GRADE_LEVEL),
                record.get(CLASSROOMS.WALI_KELAS_USER_ID),
                record.get(USERS.FULL_NAME)
            ));
    }

    public ClassroomDetailStudent getClassroomByIdStudent(UUID classroomUUID, UUID userId, String userRole){
        return dsl.select(
                CLASSROOMS.ID,
                CLASSROOMS.NAME,
                CLASSROOMS.GRADE_LEVEL,
                CLASSROOMS.WALI_KELAS_USER_ID,
                CLASSROOMS.HIBERNATED
            )
            .from(CLASSROOMS)
            .leftJoin(USERS).on(USERS.ID.eq(CLASSROOMS.WALI_KELAS_USER_ID))
            .where(CLASSROOMS.ID.eq(classroomUUID))
            .and(buildAccessCondition(userId, userRole))
            .fetchOne()
            .map(record -> new ClassroomDetailStudent(
                record.get(CLASSROOMS.ID),
                record.get(CLASSROOMS.NAME),
                record.get(CLASSROOMS.GRADE_LEVEL),
                record.get(CLASSROOMS.WALI_KELAS_USER_ID),
                record.get(CLASSROOMS.HIBERNATED),
                record.get(USERS.FULL_NAME)
            ));
    }

    public ClassroomDetail getClassroomById(UUID classroomUUID, UUID userId, String userRole){
        return dsl.select(CLASSROOMS.fields())
            .from(CLASSROOMS)
            .join(USERS).on(USERS.ID.eq(CLASSROOMS.WALI_KELAS_USER_ID))
            .where(CLASSROOMS.ID.eq(classroomUUID))
            .and(buildAccessCondition(userId, userRole))
            .fetchOne()
            .map(record -> new ClassroomDetail(
                record.get(CLASSROOMS.ID),
                record.get(CLASSROOMS.NAME),
                record.get(CLASSROOMS.JOIN_CODE),
                record.get(CLASSROOMS.GRADE_LEVEL),
                record.get(CLASSROOMS.WALI_KELAS_USER_ID),
                record.get(USERS.FULL_NAME),
                record.get(CLASSROOMS.HIBERNATED)
            ));
    }

    public ClassroomsRecord updateClassroom(
        UUID classromUUID,
        ClassroomUpdate classroomUpdate
    ) {
        return dsl.update(CLASSROOMS)
            .set(CLASSROOMS.NAME, classroomUpdate.name())
            .set(
                CLASSROOMS.WALI_KELAS_USER_ID,
                classroomUpdate.waliKelasUserId()
            )
            .set(CLASSROOMS.GRADE_LEVEL, classroomUpdate.gradeLevel())
            .set(CLASSROOMS.HIBERNATED, classroomUpdate.hibernated())
            .where(CLASSROOMS.ID.eq(classromUUID))
            .returning().fetchOne();
    }

    public int deleteClassroom(
        UUID classroomUUID
    ){
        return dsl.delete(CLASSROOMS)
            .where(CLASSROOMS.ID.eq(classroomUUID))
            .execute();
    }

    public boolean joinCodeExists(String joinCode) {
        return dsl.fetchExists(
            dsl.selectFrom(CLASSROOMS)
                .where(CLASSROOMS.JOIN_CODE.eq(joinCode))
        );
    }

    private org.jooq.Condition buildAccessCondition(UUID userId, String userRole) {
        if ("ADMIN".equals(userRole)) {
            return noCondition();
        } else if ("TEACHER".equals(userRole)) {
            return CLASSROOMS.WALI_KELAS_USER_ID.eq(userId);
        } else if ("STUDENT".equals(userRole)) {
            return CLASSROOMS.ID.in(
                dsl.select(CLASSROOM_MEMBERSHIPS.CLASSROOM_ID)
                    .from(CLASSROOM_MEMBERSHIPS)
                    .where(CLASSROOM_MEMBERSHIPS.STUDENT_ID.eq(userId))
            );
        }
        return noCondition();
    }
}
