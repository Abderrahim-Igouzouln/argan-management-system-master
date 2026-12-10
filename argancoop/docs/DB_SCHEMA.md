# Schéma de la Base de Données

## Relations

```
users ──────────────────────────────────────┐
                                            │ creePar
clients ──────────────── commandes ─────────┤
                              │             │
                         lignes_commande    │
                              │             │
produits ─────────────────────┘             │
    │                                       │
mouvements_stock                       audit_logs
                                            │
fournisseurs ──── achats_matieres           │
                └── achats_emballages       │ userId
                                            │
matieres_premieres                     users ─┘
emballages

travailleurs ──── presences
employes ──────── fiches_paie
```

## Tables (12 migrations Flyway)

| Migration | Table | Description |
|-----------|-------|-------------|
| V1 | users | Comptes utilisateurs (hash, rôle, permissions) |
| V2 | produits, mouvements_stock | Produits finis + historique stock |
| V3 | matieres_premieres, achats_matieres | MP + achats |
| V4 | emballages, achats_emballages | Emballages + achats |
| V5 | travailleurs, presences, paiements_travailleurs | RH journaliers |
| V6 | employes, fiches_paie | RH permanents |
| V7 | clients | Base clients |
| V8 | fournisseurs | Base fournisseurs |
| V9 | commandes, lignes_commande | Commandes multi-produits |
| V10 | audit_logs | Traçabilité INSERT-only |
| V11 | notifications | Centre de notifications |
| V12 | — | Insertion admin par défaut |
