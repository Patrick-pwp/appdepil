ALTER TABLE users ADD COLUMN email_verified_at DATETIME(6) NULL;

ALTER TABLE studios ADD COLUMN logo VARCHAR(255) NULL;
ALTER TABLE studios ADD COLUMN status VARCHAR(30) NOT NULL DEFAULT 'AGUARDANDO_VERIFICACAO';
ALTER TABLE studios ADD CONSTRAINT ck_studios_status CHECK (status IN ('AGUARDANDO_VERIFICACAO','ATIVO','SUSPENSO'));

-- Tokens de verificação de e-mail (e, depois, de recuperação de senha). Guardamos só o hash.
CREATE TABLE verification_tokens (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    token_hash VARCHAR(64) NOT NULL,
    type VARCHAR(20) NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    used_at DATETIME(6) NULL,
    CONSTRAINT uk_verification_tokens_hash UNIQUE (token_hash),
    CONSTRAINT ck_verification_tokens_type CHECK (type IN ('VERIFICACAO','SENHA')),
    CONSTRAINT fk_verification_tokens_user FOREIGN KEY (user_id) REFERENCES users (id)
);
