# LMS - Codename: Vladivostok
> To create an LMS based on real research I have done, I found a root cause of using Google Classroom and Report Card application. Mismatch between Excel export and import.
> So to create a lightweight LMS for my portfolio and attempted proposal at it being used at my school, here is the application.

## Tech Stack
- Backend: Spring Boot 4.0 (jOOQ, Flyway, Spring Boot Actuator, OpenAPI, and GraalVM support; Spring Security with OAuth 2.0, JUnit and Mockito for testing, Jakarta Validation for Request DTO Validation).
- Frontend: Thymeleaf + HTMX + Tailwind CSS + Alpine.js + Google Drive with Drive API and Picker API for bucket storage (client-side JavaScript)
- Database: PostgreSQL 18
- DevOps: Docker Compose + GitHub CI/CD + GitHub Registry Free + Maven, Cloudflare (Free Tier), Google Cloud Console (Free Tier). using GraalVM binary and LMSApplication that has been edited to fire an HttpRequest to the Service and check its health.

> The reasoning for which I chose the stack provided above is familiarity, speed of development, memory & budget constraint, and future development
> Familiarity, speed of development: I am the main backend engineer here. I am most familiar with Spring Boot. Even if I am learning OAuth 2.0 and Flyway, the backend foundation is the same
> Memory & budget constraint: We all know Spring Boot is heavy, and the first justification is not enough to justify Spring Boot on JVM. So as a compromise, I build Spring Boot on top of GraalVM for production. Satisfying familiarity and budget constraint
> Future development: Even if Java talent is less visible in my school, Java and Spring Boot are incredibly robust. It won't break easily because of the sheer structure provided by the backend and Package by Feature

## Command to run
> Always use ./mvnw over mvn (Local) to enforce uniformity
- Generate jOOQ Class: `./mvnw jooq-codegen:generate`
- Run the application: `./mvnw spring-boot:run`
- Run Flyway migration: `./mvnw flyway:migrate`

## Local Setup
> **Note:** For production/deployment, the project uses Docker Compose with images pulled from GitHub Container Registry (`ghcr.io`) and Cloudflare Tunnel. The steps below are for running the app locally during development.

### Prerequisites
- **JDK 25** (OpenJDK or another Java 25 distribution)
- **Docker Engine & Docker Compose**
- **Git** (and optionally GitHub CLI `gh`)

### Step-by-Step
1. **Clone the repository:**
   ```bash
   git clone https://github.com/Bernardusz/lms.git
   cd lms
   ```
   Make sure you have the latest Git version that supports SHA-256 Hashing
2. Prepare environment variables:
   Create a .env file in the project root (following .env.example provided) for PostgreSQL, Google OAuth 2.0, and school/theme settings.
3. Start PostgreSQL: Run the Database via docker compose via `docker compose up --build`
4. Save the .env configuration into your terminal: `set -a && source .env && set +a`
5. Run the flyway Migration manually: `./mvnw flyway:migrate`
6. Generate jOOQ sources `./mvnw jooq-codegen:generate`
7. Open another terminal and run `./mvnw spring-boot:run`

## User Flow (Authentication & Authorization)
1. User will not have their data saved on the Database at all. They will sign up using allowed email domain
2. User's account will be created on the first login, student must log in using their assigned Google Workspace Account
3. After login, they will be hit with incomplete profile. They will enter their:
   - Full name
   - Nomor Induk Siswa (NIS)/Nomor Induk Pegawai (NIP) or any identifier if said teacher doesn't have NIP yet
4. After completing said sign up, everyone, including teachers, will start as student and will either be given classroom code or upgraded to teacher or admin by existing admin account, defined in .env
5. Student may join a classroom/course which code has been given
6. Teacher may be promoted to a course teacher and/or Wali Kelas and gain access to see all the classroom's missing assignment
7. Admin has the privilege to do CRUD operation on accounts, usual IT stuffs.

## Pages & Authorization
### Non-Authorized Page
- /login: Login to your Google Account
- /onboarding/profile: Profile Setup, blocked from entering any other route before profile is completed

### Redirect Page
- / & /dashboard: Redirect to /dashboard/** (students/teachers/admins) based on role

### Dashboard Page
- /dashboard/students: Student dashboard
- /dashboard/teachers: Teacher dashboard
- /dashboard/admins: Admin dashboard

### Classrooms Page
- /classrooms: To see all the Classrooms available to visit
- /classrooms/join: The code to join a classroom (Student only)
- /classrooms/{classroomId}: Show the classroom's courses, students, and Wali Kelas (Everyone, not even someone from this class - For students/wali kelas of this class all the courses will be listed, while for someone from the outside will only see the member to get their phone number)
- /classrooms/{classroomId}/roster: Show who is inside this class, teachers or admin can remove students here (Wali kelas and students from this class)
- /classrooms/{classroomId}/wali-overview: See the grades of all of his/her students (Wali Kelas only)

### Courses Page
> Since courses can be independent of Classroom, because of that the courses will be decoupled from classroom

- /courses/{courseId}: List all the materials and assignments
- /courses/{courseId}/gradebook: Grade book mirroring Report card of my school
- /courses/{courseId}/stream: Download the Excel report

- /courses/{courseId}/assessments/{assessmentId}: List this specific assignment detail and the submission
- /courses/{courseId}/assessments/{assessmentId}/submissions/{submissionId}: See specific submission from a student

- /courses/{courseId}/materials/{materialId}: See specific material in a course
### Admin page
- /admin/users: See all users and manage them
- /admin/classrooms: To see all the Classrooms available and manage them(Admin only)
- /admin/rollover: To see the preview before rolling over the classroom to the next year 

## Database ER Diagram
![ER Diagram](er-diagram.svg)

```mermaid
erDiagram
    USERS ||--o| CLASSROOM_MEMBERSHIPS : "student cohort (0..1)"
    USERS ||--o| CLASSROOMS : "A single Wali kelas for a classroom"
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
        COURSES ||--o{ MATERIALS : "shares study materials"
    MATERIALS ||--o{ MATERIAL_ATTACHMENTS : "has attachments"
    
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
        uuid wali_kelas_user_id FK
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
        varchar subject_code "Maps to MGMP / Mapel"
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

    MATERIALS {
        uuid id PK
        uuid course_id FK
        varchar title "e.g. Modul VLAN & Subnetting"
        text description "Nullable notes or instructions"
        timestamptz created_at
    }

    MATERIAL_ATTACHMENTS {
        uuid id PK
        uuid material_id FK
        varchar type "DRIVE_FILE or EXTERNAL_LINK"
        varchar drive_file_id
        text url "URL of Drive file or external link"
        varchar display_name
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
- SCHOOL_GOOGLE_FONTS_URL= Google Fonts URL untuk font kustom sekolah (default: Inter)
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
- THEME_FONT_PRIMARY= Nama font primary (default: Inter)
- THEME_FONT_SECONDARY= Nama font secondary (default: Inter)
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

## Status
> v0.1.0 - Active Holiday Sprint Prototype