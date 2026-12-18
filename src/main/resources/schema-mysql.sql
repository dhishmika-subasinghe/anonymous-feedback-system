-- MySQL 8 schema for the Anonymous Student Feedback System.
-- Do not add student identifiers or any relation between access_codes and responses.

CREATE TABLE IF NOT EXISTS modules (
    module_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    module_code VARCHAR(20) NOT NULL UNIQUE,
    module_name VARCHAR(120) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS lecturers (
    lecturer_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(254) NOT NULL UNIQUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS semesters (
    semester_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    label VARCHAR(50) NOT NULL UNIQUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS users (
    user_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(254) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(30) NOT NULL,
    CONSTRAINT chk_user_role CHECK (role IN ('ADMINISTRATOR', 'DEAN', 'LECTURER_IN_CHARGE'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS questions (
    question_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    question_type VARCHAR(30) NOT NULL,
    question_text VARCHAR(300) NOT NULL,
    is_mandatory BOOLEAN NOT NULL DEFAULT TRUE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    section_code VARCHAR(50) NOT NULL DEFAULT 'GENERAL',
    CONSTRAINT chk_question_type CHECK (question_type IN ('RATING', 'MULTIPLE_CHOICE', 'TEXT'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS question_options (
    question_id BIGINT NOT NULL,
    option_position INTEGER NOT NULL,
    option_text VARCHAR(200) NOT NULL,
    PRIMARY KEY (question_id, option_position),
    CONSTRAINT chk_option_position CHECK (option_position > 0),
    CONSTRAINT fk_option_question FOREIGN KEY (question_id)
        REFERENCES questions(question_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS feedback_sessions (
    session_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    module_id BIGINT NOT NULL,
    lecturer_id BIGINT NOT NULL,
    semester_id BIGINT NOT NULL,
    open_at TIMESTAMP NOT NULL,
    close_at TIMESTAMP NOT NULL,
    enrolment INTEGER NOT NULL,
    min_responses INTEGER NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED',
    CONSTRAINT chk_session_enrolment CHECK (enrolment > 0),
    CONSTRAINT chk_session_min_responses CHECK (min_responses > 0 AND min_responses <= enrolment),
    CONSTRAINT chk_session_status CHECK (status IN ('SCHEDULED', 'OPEN', 'CLOSED')),
    CONSTRAINT chk_session_times CHECK (close_at > open_at),
    CONSTRAINT fk_session_module FOREIGN KEY (module_id) REFERENCES modules(module_id),
    CONSTRAINT fk_session_lecturer FOREIGN KEY (lecturer_id) REFERENCES lecturers(lecturer_id),
    CONSTRAINT fk_session_semester FOREIGN KEY (semester_id) REFERENCES semesters(semester_id),
    KEY idx_session_status_close (status, close_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS session_questions (
    session_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    question_position INTEGER NOT NULL,
    PRIMARY KEY (session_id, question_id),
    UNIQUE (session_id, question_position),
    CONSTRAINT chk_session_question_position CHECK (question_position > 0),
    CONSTRAINT fk_session_question_session FOREIGN KEY (session_id)
        REFERENCES feedback_sessions(session_id) ON DELETE CASCADE,
    CONSTRAINT fk_session_question_question FOREIGN KEY (question_id)
        REFERENCES questions(question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS reports (
    report_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    session_id BIGINT NOT NULL,
    report_status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    delivery_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    rejection_comment VARCHAR(1000),
    delivery_attempts INTEGER NOT NULL DEFAULT 0,
    file_path VARCHAR(1000),
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT chk_report_status CHECK (report_status IN ('DRAFT', 'PENDING_APPROVAL', 'APPROVED', 'REJECTED')),
    CONSTRAINT chk_delivery_status CHECK (delivery_status IN ('PENDING', 'SENT', 'FAILED', 'RETRYING')),
    CONSTRAINT chk_delivery_attempts CHECK (delivery_attempts >= 0),
    CONSTRAINT fk_report_session FOREIGN KEY (session_id) REFERENCES feedback_sessions(session_id),
    KEY idx_report_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS audit_log (
    audit_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    actor_user_id BIGINT NOT NULL,
    occurred_at TIMESTAMP NOT NULL,
    action_code VARCHAR(100) NOT NULL,
    CONSTRAINT fk_audit_actor FOREIGN KEY (actor_user_id) REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS access_codes (
    code_hash CHAR(64) NOT NULL PRIMARY KEY,
    session_id BIGINT NOT NULL,
    is_used BOOLEAN NOT NULL DEFAULT FALSE,
    created_date DATE NOT NULL,
    CONSTRAINT fk_code_session FOREIGN KEY (session_id) REFERENCES feedback_sessions(session_id),
    KEY idx_access_code_session_used (session_id, is_used)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- UUIDs are stored as text to work with MySQL while remaining random and unlinked to codes.
CREATE TABLE IF NOT EXISTS responses (
    response_id CHAR(36) CHARACTER SET ascii NOT NULL PRIMARY KEY,
    session_id BIGINT NOT NULL,
    submitted_date DATE NOT NULL,
    CONSTRAINT fk_response_session FOREIGN KEY (session_id) REFERENCES feedback_sessions(session_id),
    KEY idx_response_session_date (session_id, submitted_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS answers (
    response_id CHAR(36) CHARACTER SET ascii NOT NULL,
    question_id BIGINT NOT NULL,
    answer_text TEXT NOT NULL,
    PRIMARY KEY (response_id, question_id),
    CONSTRAINT fk_answer_response FOREIGN KEY (response_id)
        REFERENCES responses(response_id) ON DELETE CASCADE,
    CONSTRAINT fk_answer_question FOREIGN KEY (question_id) REFERENCES questions(question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
