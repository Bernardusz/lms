package io.github.bernardusz.lms.user;

import io.github.bernardusz.lms.jooq.tables.records.UsersRecord;
import org.jooq.DSLContext;
import org.jooq.exception.DataAccessException;
import org.springframework.stereotype.Repository;

import java.util.Locale;
import java.util.Optional;

import static io.github.bernardusz.lms.jooq.tables.Users.USERS;

@Repository
public class UserRepository {
    private final DSLContext dsl;

    public UserRepository (DSLContext dsl){
        this.dsl = dsl;
    }

    public Optional<UsersRecord> findByEmail(String email){
        String normalized = normalizeEmail(email);
        return Optional.ofNullable(
            dsl.selectFrom(USERS)
                .where(USERS.EMAIL.eq(normalized))
                .fetchOne()
        );
    }

    public UsersRecord findOrCreateOnLogin(String email, String fullName, String defaultRole) {
        String normalized = normalizeEmail(email);

        UsersRecord existing = dsl.selectFrom(USERS)
            .where(USERS.EMAIL.eq(normalized))
            .fetchOne();
        if (existing != null) {
            return existing;
        }

        // Handles race conditions cleanly if two login requests fire at once
        dsl.insertInto(USERS)
            .set(USERS.EMAIL, normalized)
            .set(USERS.FULL_NAME, fullName)
            .set(USERS.ROLE, defaultRole)
            .set(USERS.ACCOUNT_STATUS, "ACTIVE")
            .set(USERS.PROFILE_COMPLETED, false)
            .onConflict(USERS.EMAIL)
            .doNothing()
            .execute();

        UsersRecord createdOrExisting = dsl.selectFrom(USERS)
            .where(USERS.EMAIL.eq(normalized))
            .fetchOne();

        if (createdOrExisting == null) {
            throw new DataAccessException("Failed to load or create user for email: " + normalized);
        }
        return createdOrExisting;
    }

    public void updateProfile(String email, String fullName, String nisNip) {
        String normalized = normalizeEmail(email);
        dsl.update(USERS)
            .set(USERS.FULL_NAME, fullName)
            .set(USERS.NIS_NIP, nisNip)
            .set(USERS.PROFILE_COMPLETED, true)
            .where(USERS.EMAIL.eq(normalized))
            .execute();
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
