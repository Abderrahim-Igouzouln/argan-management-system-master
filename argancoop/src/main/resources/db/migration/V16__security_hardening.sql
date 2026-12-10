CREATE INDEX IF NOT EXISTS idx_users_username ON users(username);
CREATE INDEX IF NOT EXISTS idx_users_active   ON users(active, role);
CREATE INDEX IF NOT EXISTS idx_audit_user_ts  ON audit_logs(user_id, timestamp DESC);
CREATE INDEX IF NOT EXISTS idx_audit_action   ON audit_logs(action, timestamp DESC);

ALTER TABLE commandes ADD CONSTRAINT IF NOT EXISTS chk_numero_format
    CHECK (numero LIKE 'CMD-%');

ALTER TABLE lignes_commande ADD CONSTRAINT IF NOT EXISTS chk_quantite_positive
    CHECK (quantite > 0);

ALTER TABLE lignes_commande ADD CONSTRAINT IF NOT EXISTS chk_prix_positif
    CHECK (prix_unitaire > 0);

ALTER TABLE lignes_commande ADD CONSTRAINT IF NOT EXISTS chk_sous_total_positif
    CHECK (sous_total >= 0);

CREATE TABLE IF NOT EXISTS revoked_tokens (
    id         UUID PRIMARY KEY ,
    jti        VARCHAR(100) UNIQUE NOT NULL,
    user_id    UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    revoked_at TIMESTAMP NOT NULL DEFAULT NOW(),
    expires_at TIMESTAMP NOT NULL,
    reason     VARCHAR(50) DEFAULT 'LOGOUT'
);

CREATE INDEX IF NOT EXISTS idx_revoked_tokens_jti     ON revoked_tokens(jti);
CREATE INDEX IF NOT EXISTS idx_revoked_tokens_expires ON revoked_tokens(expires_at);
