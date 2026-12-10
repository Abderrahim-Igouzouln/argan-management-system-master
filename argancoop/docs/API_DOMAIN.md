# API Domaine — Contrats des Use Cases

## auth

```
LoginUseCase(Input: username, password) → Output(user, token)
LogoutUseCase(Input: token) → void
ChangePasswordUseCase(Input: userId, oldPassword, newPassword) → void
```

## commandes

```
CreateCommandeUseCase(Input: clientId, lignes[], remise, frais, notes, creePar) → Commande
AnnulerCommandeUseCase(Input: commandeNumero, motif, annulePar) → void
ConfirmCommandeUseCase(Input: commandeNumero) → void
GenererFactureUseCase(Input: commandeNumero) → byte[] (PDF)
```

## produits

```
CreateProduitUseCase(Input: ProduitFormDTO) → Produit
UpdateProduitUseCase(Input: id, ProduitFormDTO) → Produit
DeleteProduitUseCase(Input: id) → void
AdjustStockUseCase(Input: produitId, type, quantite) → void
```

## rapports

```
GenererRapportVentesUseCase(Input: dateDebut, dateFin) → byte[] (PDF)
ExporterExcelUseCase(Input: type, filtre) → byte[] (.xlsx)
```
