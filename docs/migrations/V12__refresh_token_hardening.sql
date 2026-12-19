--V12__refresh_token_hardening.sql
DELETE FROM refresh_tokens;

ALTER TABLE refresh_tokens RENAME COLUMN token to TOKEN_HASH;
ALTER TABLE refresh_tokens ALTER COLUMN token_hash TYPE varchar(64);

ALTER TABLE refresh_tokens
    add column family_id UUID NOT NULL DEFAULT gen_random_uuid();

 CREATE INDEX idx_REFRESH_TOKENS_FAMILY ON REFRESH_TOKENS(FAMILY_ID);
 CREATE INDEX idx_REFRESH_EXPIRES ON REFRESH_TOKENS(EXPIRES_AT);