CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(190) NOT NULL,
    password VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    role VARCHAR(20) NOT NULL,
    timezone VARCHAR(60) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    CONSTRAINT uk_users_email UNIQUE (email)
);

CREATE TABLE studios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    name VARCHAR(120) NOT NULL,
    slug VARCHAR(60) NOT NULL,
    address VARCHAR(190),
    cep VARCHAR(9),
    city VARCHAR(80),
    state VARCHAR(2),
    min_advance_hours INT NOT NULL,
    deleted_at DATETIME(6) NULL,
    CONSTRAINT uk_studios_slug UNIQUE (slug),
    CONSTRAINT fk_studios_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE procedures (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    studio_id BIGINT NOT NULL,
    name VARCHAR(120) NOT NULL,
    price_cents BIGINT NOT NULL,
    cost_cents BIGINT NOT NULL,
    duration_minutes INT NOT NULL,
    is_public BOOLEAN NOT NULL,
    active BOOLEAN NOT NULL,
    CONSTRAINT fk_procedures_studio FOREIGN KEY (studio_id) REFERENCES studios (id)
);

CREATE TABLE clients (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    studio_id BIGINT NOT NULL,
    name VARCHAR(120) NOT NULL,
    phone_e164 VARCHAR(20) NOT NULL,
    email VARCHAR(190),
    birthdate DATE,
    notes VARCHAR(1000),
    active BOOLEAN NOT NULL,
    CONSTRAINT uk_clients_phone UNIQUE (studio_id, phone_e164),
    CONSTRAINT fk_clients_studio FOREIGN KEY (studio_id) REFERENCES studios (id)
);

CREATE TABLE appointments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    studio_id BIGINT NOT NULL,
    professional_id BIGINT NOT NULL,
    client_id BIGINT NOT NULL,
    procedure_id BIGINT NOT NULL,
    starts_at DATETIME(6) NOT NULL,
    ends_at DATETIME(6) NOT NULL,
    status VARCHAR(20) NOT NULL,
    source VARCHAR(20) NOT NULL,
    is_paid BOOLEAN NOT NULL,
    paid_at DATETIME(6) NULL,
    price_cents BIGINT NOT NULL,
    cost_cents BIGINT NOT NULL,
    duration_minutes INT NOT NULL,
    notes VARCHAR(1000),
    confirmed_at DATETIME(6) NULL,
    canceled_reason VARCHAR(255),
    CONSTRAINT ck_appointments_status CHECK (status IN ('PENDENTE','AGENDADO','REALIZADO','CANCELADO','FALTOU')),
    CONSTRAINT fk_appointments_studio FOREIGN KEY (studio_id) REFERENCES studios (id),
    CONSTRAINT fk_appointments_professional FOREIGN KEY (professional_id) REFERENCES users (id),
    CONSTRAINT fk_appointments_client FOREIGN KEY (client_id) REFERENCES clients (id),
    CONSTRAINT fk_appointments_procedure FOREIGN KEY (procedure_id) REFERENCES procedures (id)
);
CREATE INDEX idx_appointments_studio_start ON appointments (studio_id, starts_at);

CREATE TABLE business_hours (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    studio_id BIGINT NOT NULL,
    weekday INT NOT NULL,
    opens_at TIME,
    closes_at TIME,
    break_start TIME,
    break_end TIME,
    is_closed BOOLEAN NOT NULL,
    CONSTRAINT uk_business_hours_day UNIQUE (studio_id, weekday),
    CONSTRAINT fk_business_hours_studio FOREIGN KEY (studio_id) REFERENCES studios (id)
);

CREATE TABLE schedule_blocks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    studio_id BIGINT NOT NULL,
    starts_at DATETIME(6) NOT NULL,
    ends_at DATETIME(6) NOT NULL,
    reason VARCHAR(190),
    CONSTRAINT fk_schedule_blocks_studio FOREIGN KEY (studio_id) REFERENCES studios (id)
);
