CREATE INDEX IF NOT EXISTS idx_commandes_statut    ON commandes(statut);
CREATE INDEX IF NOT EXISTS idx_commandes_date      ON commandes(date_commande DESC);
CREATE INDEX IF NOT EXISTS idx_commandes_client    ON commandes(client_id);
CREATE INDEX IF NOT EXISTS idx_lignes_commande_id  ON lignes_commande(commande_id);
CREATE INDEX IF NOT EXISTS idx_produits_categorie  ON produits(categorie);
CREATE INDEX IF NOT EXISTS idx_produits_stock      ON produits(stock_actuel, stock_minimum);
CREATE INDEX IF NOT EXISTS idx_matieres_type       ON matieres_premieres(type_matiere);
CREATE INDEX IF NOT EXISTS idx_audit_timestamp      ON audit_logs(timestamp DESC);
