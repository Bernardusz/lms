# LMS - Codename: Vladivostok
> To create an LMS based on real research I have done, I found a root cause of using Google Classroom and Report Card application. Mismatch between Excel export and import.
> So to create a lightweight LMS for my portfolio and attempted proposal at it being used at my school, here is the application.

## Database ER Diagram
![ER Diagram](er-diagram.png)

```puml
erDiagram
    USERS ||--o| CLASSROOM_MEMBERSHIPS : "student cohort (0..1)"
    CLASSROOMS ||--o{ CLASSROOM_MEMBERSHIPS : "contains"
    USERS ||--o{ COURSES : "teaches (teacher_id)"
    CLASSROOMS ||--o{ COURSES : "target classroom"
    USERS ||--o{ ENROLLMENTS : "enrolled in"
    COURSES ||--o{ ENROLLMENTS : "has students"
    COURSES ||--o{ ASSESSMENTS : "has gradebook items"
    ASSESSMENTS ||--o{ SUBMISSIONS : "receives"
    ASSESSMENTS ||--o{ ASSESSMENT_ATTACHMENTS : "receives"
    USERS ||--o{ SUBMISSIONS : "student work"
    SPRING_SESSION ||--o{ SPRING_SESSION_ATTRIBUTES : "stores state"
    SUBMISSIONS ||--o{ SUBMISSION_ATTACHMENTS : "Receives"
    USERS {
        uuid id PK
        varchar email UK "Google OAuth2"
        varchar full_name "Editable at onboarding"
        varchar nis_nip "Nullable until onboarding"
        varchar role "STUDENT | TEACHER | ADMIN"
        varchar account_status "ACTIVE | HIBERNATED"
        boolean profile_completed "False until self-onboarding"
        timestamptz created_at
    }

    CLASSROOMS {
        uuid id PK
        varchar name UK "e.g. X TKJ 1, XII TKJ 1 - Hibernation (2026)"
        varchar join_code UK
        int grade_level "10, 11, 12, or 99 (Hibernated)"
        boolean hibernated "True for graduated XII cohorts"
    }

    CLASSROOM_MEMBERSHIPS {
        uuid student_id PK, FK "1-to-1 with student user"
        uuid classroom_id FK
        timestamptz joined_at
    }

    COURSES {
        uuid id PK
        varchar title "e.g. Administrasi Infrastruktur Jaringan"
        varchar subject_code "Maps to MGMP / LouisVox mapel"
        varchar academic_year "e.g. 2026/2027"
        uuid teacher_id FK
        uuid classroom_id FK "Nullable (for cross-class electives)"
        varchar join_code UK "Optional revocable invite code"
        boolean archived "True on annual rollover"
        timestamptz created_at
    }

    ENROLLMENTS {
        uuid course_id PK, FK
        uuid student_id PK, FK
        timestamptz enrolled_at
    }

    ASSESSMENTS {
        uuid id PK
        uuid course_id FK
        varchar title "e.g. Praktik VLAN / Ulangan Harian 1"
        varchar category "FORMATIF | PROYEK | SUMATIF"
        varchar tp_code "Optional MGMP Tujuan Pembelajaran tag"
        boolean requires_submission "False for Grade-Only / Offline slots"
        int max_score "Default 100"
        timestamptz due_at
        timestamptz created_at
    }

    ASSESSMENT_ATTACHMENTS {
        uuid id PK
        uuid assessment_id FK
        varchar type "DRIVE_FILE or EXTERNAL_LINK"
        varchar drive_file_id
        text url "URL of Drive file"
        varchar display_name
        timestamptz created_at
    }

    SUBMISSIONS {
        uuid id PK
        uuid assessment_id FK
        uuid student_id FK
        int score "Nullable until graded"
        text teacher_feedback "Nullable"
        timestamptz submitted_at "Nullable"
        timestamptz graded_at "Nullable"
    }

    SUBMISSION_ATTACHMENTS {
        uuid id PK
        uuid submission_id FK
        varchar type "DRIVE_FILE or EXTERNAL_LINK"
        varchar drive_file_id
        text url "URL of Drive file"
        varchar display_name
        timestamptz created_at
    }

    SPRING_SESSION {
        char primary_id PK
        char session_id UK
        bigint creation_time
        bigint last_access_time
        int max_inactive_interval
        bigint expiry_time
        varchar principal_name
    }

    SPRING_SESSION_ATTRIBUTES {
        char session_primary_id PK, FK
        varchar attribute_name PK
        bytea attribute_bytes
    }

    OAUTH2_AUTHORIZED_CLIENT {
        varchar client_registration_id PK
        varchar principal_name PK
        varchar access_token_type
        bytea access_token_value
        timestamptz access_token_issued_at
        timestamptz access_token_expires_at
        varchar access_token_scopes
        bytea refresh_token_value
        timestamptz refresh_token_issued_at
        timestamptz created_at
    }
```

## Env field
- APP_IMAGE=Image di GitHub Public Free Registry
- APP_TAG=Berisi tag untuk nama kontainer
- APP_CONTAINER_NAME= Berisi nama kontainer aplikasi (lms-vladivostok-1-0-0)
- APP_PORT= Port lokal aplikasi (default ke 8080)
- TZ=Timezone (Asia/Jakarta)
- SCHOOL_NAME= Nama sekolah yang diinjeksi ke Spring Boot dan HTML
- SCHOOL_SHORT_NAME= Nama panggilan sekolah pendek
- SCHOOL_ACADEMIC_YEAR= Tahun akademik sekolah
- SCHOOL_LOGO= Logo file sekolah di direktori yang sama (./logo.png)
- THEME_PRIMARY= Warna primary website sekolah
- THEME_SECONDARY= Warna secondary website sekolah
- THEME_TERTIARY= Warna tertiary website sekolah
- THEME_PRIMARY_FG_LIGHT= Warna tulisan mode terang
- THEME_PRIMARY_FG_DARK= Warna tulisan mode gelap
- THEME_SECONDARY_FG_LIGHT= Warna tulisan secondary mode terang
- THEME_SECONDARY_FG_DARK= Warna tulisan secondary mode gelap
- THEME_PRIMARY_BG_LIGHT= Warna background mode terang
- THEME_PRIMARY_BG_DARK= Warna background mode gelap
- THEME_SECONDARY_BG_LIGHT= Warna background secondary mode terang
- THEME_SECONDARY_BG_DARK= Warna background secondary mode gelap
- POSTGRES_DB= Nama database dalam Server PostgreSQL
- POSTGRES_USER= Nama user dalam database
- POSTGRES_PASSWORD= Password user
- ALLOWED_EMAIL_DOMAINS= Domain alamat email yang diizinkan self-onboarding.
- INITIAL_ADMIN_EMAILS= Alamat email 1 admin awal yang langsung dinaikkan menjadi admin
- ALLOWED_EMAILS= Mengizinkan alamat email khusus di luar domain sekolah untuk diizinkan masuk
- GOOGLE_CLIENT_ID= Client ID untuk OAuth2.0
- GOOGLE_CLIENT_SECRET= Client Secret Google untuk OAuth 2.0
- GOOGLE_PICKER_API_KEY= Api Key untuk Google Picker API
- GOOGLE_CLOUD_PROJECT_NUMBER= Project Number milik Projek Google Cloud
- CLOUDFLARE_TUNNEL_TOKEN= Token Cloudflare Tunnel

## Command to run
> Always use ./mvnw over mvn (Local) to enforce uniformity
- Generate jOOQ Class: `./mvnw jooq-codegen:generate`
- Run the application: `./mvnw spring-boot:run`
- Run Flyway migration: `./mvnw flyway:migrate`

## Status
> v0.1.0 - Active Holiday Sprint Prototype