-- Add remise_ligne column to lignes_commande for per-line discount support
ALTER TABLE lignes_commande ADD COLUMN IF NOT EXISTS remise_ligne DECIMAL(5,4) DEFAULT 0;

-- Performance indexes
CREATE INDEX IF NOT EXISTS idx_lignes_produit ON lignes_commande(produit_id);
