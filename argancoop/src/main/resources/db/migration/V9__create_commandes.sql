CREATE TABLE commandes (
    id UUID PRIMARY KEY ,
    numero VARCHAR(20) NOT NULL UNIQUE,
    client_id UUID NOT NULL REFERENCES clients(id),
    statut VARCHAR(20) NOT NULL DEFAULT 'EN_ATTENTE',
    date_commande TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    date_livraison TIMESTAMP,
    remise DECIMAL(10,2) DEFAULT 0,
    frais_livraison DECIMAL(10,2) DEFAULT 0,
    notes TEXT,
    cree_par UUID REFERENCES users(id),
    motif_annulation TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE TABLE lignes_commande (
    id UUID PRIMARY KEY ,
    commande_id UUID NOT NULL REFERENCES commandes(id) ON DELETE CASCADE,
    produit_id UUID NOT NULL REFERENCES produits(id),
    nom_produit_snapshot VARCHAR(200) NOT NULL,
    quantite INT NOT NULL CHECK (quantite > 0),
    prix_unitaire DECIMAL(10,2) NOT NULL,
    sous_total DECIMAL(10,2) NOT NULL
);

CREATE INDEX idx_commandes_client ON commandes(client_id);
CREATE INDEX idx_commandes_statut ON commandes(statut);
CREATE INDEX idx_commandes_date ON commandes(date_commande);
CREATE INDEX idx_lignes_commande ON lignes_commande(commande_id);
