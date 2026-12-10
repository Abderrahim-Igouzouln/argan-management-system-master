CREATE TABLE IF NOT EXISTS inventaires (
    id           UUID PRIMARY KEY ,
    date_debut   TIMESTAMP NOT NULL,
    date_fin     TIMESTAMP,
    statut       VARCHAR(20) NOT NULL DEFAULT 'EN_COURS',
    notes        TEXT,
    cree_par     UUID REFERENCES users(id),
    created_at   TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS lignes_inventaire (
    id              UUID PRIMARY KEY ,
    inventaire_id   UUID NOT NULL REFERENCES inventaires(id) ON DELETE CASCADE,
    produit_id      UUID NOT NULL REFERENCES produits(id),
    stock_theorique INTEGER NOT NULL,
    stock_physique  INTEGER,
    ecart           INTEGER,
    notes           TEXT
);
