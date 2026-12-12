-- ============================================================================
-- 1. Spring Session JDBC (PostgreSQL)
-- ============================================================================
CREATE TABLE SPRING_SESSION (
    PRIMARY_ID CHAR(36) NOT NULL,
    SESSION_ID CHAR(36) NOT NULL,
    CREATION_TIME BIGINT NOT NULL,
    LAST_ACCESS_TIME BIGINT NOT NULL,
    MAX_INACTIVE_INTERVAL INT NOT NULL,
    EXPIRY_TIME BIGINT NOT NULL,
    PRINCIPAL_NAME VARCHAR(100),
    CONSTRAINT SPRING_SESSION_PK PRIMARY KEY (PRIMARY_ID)
);

CREATE UNIQUE INDEX SPRING_SESSION_IX1 ON SPRING_SESSION (SESSION_ID);
CREATE INDEX SPRING_SESSION_IX2 ON SPRING_SESSION (EXPIRY_TIME);
CREATE INDEX SPRING_SESSION_IX3 ON SPRING_SESSION (PRINCIPAL_NAME);

CREATE TABLE SPRING_SESSION_ATTRIBUTES (
   SESSION_PRIMARY_ID CHAR(36) NOT NULL,
   ATTRIBUTE_NAME VARCHAR(200) NOT NULL,
   ATTRIBUTE_BYTES BYTEA NOT NULL,
   CONSTRAINT SPRING_SESSION_ATTRIBUTES_PK PRIMARY KEY (SESSION_PRIMARY_ID, ATTRIBUTE_NAME),
   CONSTRAINT SPRING_SESSION_ATTRIBUTES_FK FOREIGN KEY (SESSION_PRIMARY_ID) REFERENCES SPRING_SESSION(PRIMARY_ID) ON DELETE CASCADE
);

-- ============================================================================
-- 2. Spring Security OAuth2 Authorized Client
-- ============================================================================
CREATE TABLE oauth2_authorized_client (
      client_registration_id varchar(100) NOT NULL,
      principal_name varchar(200) NOT NULL,
      access_token_type varchar(100) NOT NULL,
      access_token_value bytea NOT NULL,
      access_token_issued_at TIMESTAMPTZ NOT NULL,
      access_token_expires_at TIMESTAMPTZ NOT NULL,
      access_token_scopes varchar(1000) DEFAULT NULL,
      refresh_token_value bytea DEFAULT NULL,
      refresh_token_issued_at TIMESTAMPTZ DEFAULT NULL,
      created_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL,
      PRIMARY KEY (client_registration_id, principal_name)
);

-- ============================================================================
-- 3. Pokoleniya LMS Core Domain Tables
-- ============================================================================
CREATE TABLE users (
    id                UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    email             VARCHAR(255) NOT NULL UNIQUE,
    full_name         VARCHAR(255) NOT NULL,
    nis_nip           VARCHAR(50),
    role              VARCHAR(20)  NOT NULL DEFAULT 'STUDENT',
    account_status    VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    profile_completed BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_users_role CHECK (role IN ('STUDENT', 'TEACHER', 'ADMIN')),
    CONSTRAINT chk_users_status CHECK (account_status IN ('ACTIVE', 'HIBERNATED'))
);

CREATE TABLE classrooms (
    id          UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    name        VARCHAR(150) NOT NULL UNIQUE,
    join_code   VARCHAR(32)  NOT NULL UNIQUE,
    grade_level INT          NOT NULL,
    hibernated  BOOLEAN      NOT NULL DEFAULT FALSE,
    CONSTRAINT chk_classrooms_grade CHECK (grade_level IN (10, 11, 12, 99))
);

CREATE TABLE classroom_memberships (
   student_id   UUID        PRIMARY KEY REFERENCES users (id) ON DELETE CASCADE,
   classroom_id UUID        NOT NULL REFERENCES classrooms (id) ON DELETE RESTRICT,
   joined_at    TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_classroom_memberships_classroom ON classroom_memberships (classroom_id);

CREATE TABLE courses (
    id            UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    title         VARCHAR(200) NOT NULL,
    subject_code  VARCHAR(50)  NOT NULL,
    academic_year VARCHAR(20)  NOT NULL,
    teacher_id    UUID         NOT NULL REFERENCES users (id) ON DELETE RESTRICT,
    classroom_id  UUID         REFERENCES classrooms (id) ON DELETE SET NULL,
    join_code     VARCHAR(32)  UNIQUE,
    archived      BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_courses_teacher ON courses (teacher_id);
CREATE INDEX idx_courses_classroom ON courses (classroom_id);

CREATE TABLE enrollments (
     course_id   UUID        NOT NULL REFERENCES courses (id) ON DELETE CASCADE,
     student_id  UUID        NOT NULL REFERENCES users (id) ON DELETE CASCADE,
     enrolled_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
     PRIMARY KEY (course_id, student_id)
);

CREATE INDEX idx_enrollments_student ON enrollments (student_id);

CREATE TABLE assessments (
     id                  UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
     course_id           UUID         NOT NULL REFERENCES courses (id) ON DELETE CASCADE,
     title               VARCHAR(200) NOT NULL,
     category            VARCHAR(20)  NOT NULL,
     tp_code             VARCHAR(50),
     requires_submission BOOLEAN      NOT NULL DEFAULT TRUE,
     max_score           INT          NOT NULL DEFAULT 100,
     due_at              TIMESTAMPTZ,
     created_at          TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
     CONSTRAINT chk_assessments_category CHECK (category IN ('FORMATIF', 'PROYEK', 'SUMATIF')),
     CONSTRAINT chk_assessments_max_score CHECK (max_score > 0)
);

CREATE INDEX idx_assessments_course ON assessments (course_id);

CREATE TABLE assessment_attachments (
    id            UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    assessment_id UUID         NOT NULL REFERENCES assessments (id) ON DELETE CASCADE,
    type          VARCHAR(20)  NOT NULL, -- 'DRIVE_FILE' or 'EXTERNAL_LINK'
    drive_file_id VARCHAR(255),
    url           TEXT,
    display_name  VARCHAR(255) NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_assessment_attachment_type CHECK (type IN ('DRIVE_FILE', 'EXTERNAL_LINK'))
);


CREATE TABLE submissions (
     id              UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
     assessment_id   UUID         NOT NULL REFERENCES assessments (id) ON DELETE CASCADE,
     student_id      UUID         NOT NULL REFERENCES users (id) ON DELETE CASCADE,
     score           INT,
     teacher_feedback TEXT,
     submitted_at    TIMESTAMPTZ,
     graded_at       TIMESTAMPTZ,
     CONSTRAINT uq_submissions_assessment_student UNIQUE (assessment_id, student_id),
     CONSTRAINT chk_submissions_score CHECK (score IS NULL OR score >= 0)
);

CREATE INDEX idx_submissions_student ON submissions (student_id);

CREATE TABLE submission_attachments (
    id            UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    submission_id UUID         NOT NULL REFERENCES submissions(id) ON DELETE CASCADE,
    type          VARCHAR(20)  NOT NULL, -- 'DRIVE_FILE' or 'EXTERNAL_LINK'
    drive_file_id VARCHAR(255),
    url           TEXT,
    display_name  VARCHAR(255) NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_submission_attachment_type CHECK (type IN ('DRIVE_FILE', 'EXTERNAL_LINK'))
);