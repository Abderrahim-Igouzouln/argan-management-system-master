CREATE TABLE matieres_premieres (
    id UUID PRIMARY KEY ,
    nom_fr VARCHAR(200) NOT NULL,
    nom_ar VARCHAR(200) NOT NULL,
    type_matiere VARCHAR(30) NOT NULL,
    unite VARCHAR(20) NOT NULL,
    prix_unitaire_moyen DECIMAL(10,2),
    stock_actuel DECIMAL(10,2) NOT NULL DEFAULT 0,
    stock_minimum DECIMAL(10,2) NOT NULL DEFAULT 10,
    fournisseur_principal_id UUID,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE TABLE achats_matieres (
    id UUID PRIMARY KEY ,
    matiere_id UUID NOT NULL REFERENCES matieres_premieres(id),
    fournisseur_id UUID,
    quantite DECIMAL(10,2) NOT NULL,
    prix_unitaire DECIMAL(10,2) NOT NULL,
    montant_total DECIMAL(10,2) NOT NULL,
    date_achat DATE NOT NULL,
    numero_lot VARCHAR(50),
    notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
