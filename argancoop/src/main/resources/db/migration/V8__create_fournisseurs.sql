CREATE TABLE fournisseurs (
    id UUID PRIMARY KEY ,
    nom VARCHAR(200) NOT NULL,
    contact VARCHAR(100),
    telephone VARCHAR(20),
    email VARCHAR(150),
    adresse TEXT,
    ville VARCHAR(100),
    type_fournisseur VARCHAR(20) NOT NULL DEFAULT 'MIXTE',
    conditions_paiement VARCHAR(100),
    total_achats DECIMAL(12,2) NOT NULL DEFAULT 0,
    actif BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);
