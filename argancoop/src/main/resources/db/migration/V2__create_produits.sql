CREATE TABLE produits (
    id UUID PRIMARY KEY ,
    reference VARCHAR(20) NOT NULL UNIQUE,
    nom_fr VARCHAR(200) NOT NULL,
    nom_ar VARCHAR(200) NOT NULL,
    categorie VARCHAR(30) NOT NULL,
    unite VARCHAR(20) NOT NULL,
    prix_vente DECIMAL(10,2) NOT NULL,
    prix_revient DECIMAL(10,2),
    stock_actuel INT NOT NULL DEFAULT 0,
    stock_minimum INT NOT NULL DEFAULT 5,
    description TEXT,
    photo BYTEA,
    actif BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE TABLE mouvements_stock (
    id UUID PRIMARY KEY ,
    produit_id UUID NOT NULL REFERENCES produits(id),
    type VARCHAR(10) NOT NULL,
    quantite INT NOT NULL,
    stock_avant INT NOT NULL,
    stock_apres INT NOT NULL,
    reference VARCHAR(50),
    notes TEXT,
    cree_par UUID REFERENCES users(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
