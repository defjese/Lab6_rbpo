CREATE TABLE user_sessions (
                               id                   UUID PRIMARY KEY,
                               username             VARCHAR(50)  NOT NULL,
                               device_id            VARCHAR(100),
                               access_token         TEXT         NOT NULL,
                               refresh_token        TEXT         NOT NULL,
                               access_token_expiry  TIMESTAMP WITH TIME ZONE NOT NULL,
                               refresh_token_expiry TIMESTAMP WITH TIME ZONE NOT NULL,
                               status               VARCHAR(20)  NOT NULL,
                               CONSTRAINT uk_user_sessions_refresh UNIQUE (refresh_token),
                               CONSTRAINT ck_user_sessions_status
                                   CHECK (status IN ('ACTIVE', 'USED', 'REVOKED'))
);

GRANT SELECT, INSERT, UPDATE ON user_sessions TO tournament_app;