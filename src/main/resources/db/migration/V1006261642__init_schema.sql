CREATE TABLE IF NOT EXISTS users (
    id UUID NOT NULL DEFAULT gen_random_uuid(),
    phone VARCHAR(12) UNIQUE DEFAULT NULL,

    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT check_phone_valid CHECK (phone ~ '^[0-9]{12}$')
);

CREATE INDEX idx_user_profile_phone ON users (phone);