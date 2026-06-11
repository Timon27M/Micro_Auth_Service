CREATE TABLE IF NOT EXISTS user_credentials (
    id UUID NOT NULL DEFAULT gen_random_uuid(),
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(12) UNIQUE DEFAULT NULL,

    CONSTRAINT pk_users PRIMARY KEY (id),

    CONSTRAINT check_email_valid CHECK ( email ~ '^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$' ),
    CONSTRAINT check_phone_valid CHECK (phone ~ '^[0-9]{12}$')
);

CREATE INDEX idx_user_profile_phone ON user_credentials (phone);
CREATE INDEX idx_user_profile_email ON user_credentials (email);