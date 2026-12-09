-- V1: LMS asosiy sxemasi (ERD: docs/ERD.md)

-- Foydalanuvchilar: admin, o'qituvchi, talaba — bitta jadvalda, rol ustuni bilan.
CREATE TABLE users (
    id            BIGSERIAL    PRIMARY KEY,
    login         VARCHAR(50)  NOT NULL,
    password_hash VARCHAR(100) NOT NULL,          -- faqat BCrypt hash, ochiq parol hech qachon
    full_name     VARCHAR(150) NOT NULL,
    role          VARCHAR(20)  NOT NULL,
    created_at    TIMESTAMP    NOT NULL DEFAULT now(),
    CONSTRAINT uq_users_login UNIQUE (login),     -- US-3.2: bir xil login bilan ikkinchi akkaunt yo'q
    CONSTRAINT ck_users_role  CHECK (role IN ('ADMIN', 'TEACHER', 'STUDENT'))
);

-- Guruh: bitta o'qituvchi (US-3.3).
CREATE TABLE study_groups (
    id          BIGSERIAL    PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    teacher_id  BIGINT       NOT NULL REFERENCES users (id),
    created_at  TIMESTAMP    NOT NULL DEFAULT now(),
    CONSTRAINT uq_study_groups_name UNIQUE (name)
);
CREATE INDEX ix_study_groups_teacher ON study_groups (teacher_id);

-- Guruh <-> talaba (ko'pga-ko'p): talaba bir nechta guruhda o'qishi mumkin (US-3.3).
CREATE TABLE group_students (
    group_id    BIGINT    NOT NULL REFERENCES study_groups (id) ON DELETE CASCADE,
    student_id  BIGINT    NOT NULL REFERENCES users (id),
    joined_at   TIMESTAMP NOT NULL DEFAULT now(),
    PRIMARY KEY (group_id, student_id)
);
CREATE INDEX ix_group_students_student ON group_students (student_id);

-- Haftalik dars jadvali: hafta kuni, boshlanish va tugash vaqti (US-3.4).
CREATE TABLE schedule_slots (
    id           BIGSERIAL PRIMARY KEY,
    group_id     BIGINT    NOT NULL REFERENCES study_groups (id) ON DELETE CASCADE,
    day_of_week  SMALLINT  NOT NULL,              -- 1 = dushanba ... 7 = yakshanba (ISO)
    start_time   TIME      NOT NULL,
    end_time     TIME      NOT NULL,
    CONSTRAINT ck_schedule_day  CHECK (day_of_week BETWEEN 1 AND 7),
    CONSTRAINT ck_schedule_time CHECK (end_time > start_time)
);
CREATE INDEX ix_schedule_slots_group ON schedule_slots (group_id);

-- Davomat: bitta dars (guruh + sana) uchun har talabaga bitta belgi (US-3.5).
CREATE TABLE attendance (
    id           BIGSERIAL   PRIMARY KEY,
    group_id     BIGINT      NOT NULL REFERENCES study_groups (id) ON DELETE CASCADE,
    student_id   BIGINT      NOT NULL REFERENCES users (id),
    lesson_date  DATE        NOT NULL,
    status       VARCHAR(10) NOT NULL,
    updated_at   TIMESTAMP   NOT NULL DEFAULT now(),
    CONSTRAINT ck_attendance_status CHECK (status IN ('PRESENT', 'ABSENT', 'LATE')),
    CONSTRAINT uq_attendance UNIQUE (group_id, student_id, lesson_date)
);
CREATE INDEX ix_attendance_student ON attendance (student_id);

-- Baho: 1 dan 5 gacha (US-3.6). Bir talabaga bir nechta baho qo'yilishi mumkin.
CREATE TABLE grades (
    id          BIGSERIAL PRIMARY KEY,
    group_id    BIGINT    NOT NULL REFERENCES study_groups (id) ON DELETE CASCADE,
    student_id  BIGINT    NOT NULL REFERENCES users (id),
    value       SMALLINT  NOT NULL,
    grade_date  DATE      NOT NULL,
    created_at  TIMESTAMP NOT NULL DEFAULT now(),
    CONSTRAINT ck_grades_value CHECK (value BETWEEN 1 AND 5)
);
CREATE INDEX ix_grades_group_student ON grades (group_id, student_id);
CREATE INDEX ix_grades_student ON grades (student_id);
