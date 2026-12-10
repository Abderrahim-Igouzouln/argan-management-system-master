CREATE TABLE emballages (
    id UUID PRIMARY KEY ,
    nom_fr VARCHAR(200) NOT NULL,
    nom_ar VARCHAR(200) NOT NULL,
    type_emballage VARCHAR(30) NOT NULL,
    unite VARCHAR(20) NOT NULL,
    prix_unitaire_moyen DECIMAL(10,2),
    stock_actuel INT NOT NULL DEFAULT 0,
    stock_minimum INT NOT NULL DEFAULT 20,
    fournisseur_principal_id UUID,
    dimensions VARCHAR(100),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE TABLE achats_emballages (
    id UUID PRIMARY KEY ,
    emballage_id UUID NOT NULL REFERENCES emballages(id),
    fournisseur_id UUID,
    quantite INT NOT NULL,
    prix_unitaire DECIMAL(10,2) NOT NULL,
    montant_total DECIMAL(10,2) NOT NULL,
    date_achat DATE NOT NULL,
    notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
