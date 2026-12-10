CREATE TABLE travailleurs (
    id UUID PRIMARY KEY ,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    cin VARCHAR(20) UNIQUE,
    telephone VARCHAR(20),
    taux_journalier DECIMAL(10,2) NOT NULL,
    tache_principale VARCHAR(30),
    actif BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE TABLE presences (
    id UUID PRIMARY KEY ,
    travailleur_id UUID NOT NULL REFERENCES travailleurs(id),
    date DATE NOT NULL,
    present BOOLEAN NOT NULL DEFAULT FALSE,
    taux_applique DECIMAL(10,2),
    notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(travailleur_id, date)
);

CREATE TABLE paiements_travailleurs (
    id UUID PRIMARY KEY ,
    travailleur_id UUID NOT NULL REFERENCES travailleurs(id),
    montant DECIMAL(10,2) NOT NULL,
    date_paiement DATE NOT NULL,
    periode_debut DATE NOT NULL,
    periode_fin DATE NOT NULL,
    notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
