# Sécurité — ArganCoop

## Authentification

- **Algorithme** : PBKDF2WithHmacSHA512
- **Itérations** : 600 000 (NIST SP 800-63B)
- **Sel** : 256 bits aléatoire par utilisateur
- **Stockage** : `salt:hash` encodé en Base64

## Sessions

- **JWT** signé avec HMAC-SHA256 (ES256 en prod)
- **Expiration** : 8 heures
- **Refresh** : 4 heures si actif
- **Révocation** : Blacklist en mémoire (ConcurrentHashMap)

## Contrôle d'Accès

RBAC (Role-Based Access Control) + ABAC (Attribute-Based) :

```java
@RequiresPermission("COMMANDE_CANCEL")
public void annulerCommande(AnnulerCommandeUseCase.Input input) { ... }
```

| Rôle | Accès |
|------|-------|
| SUPER_ADMIN | Tout |
| ADMIN | Tout sauf admin système |
| MANAGER | Métier (commandes, produits, RH) |
| AGENT | Saisie commandes, consultation |
| LECTEUR | Lecture seule |

## Protection

- Compte verrouillé après 5 échecs (délai exponentiel)
- Mots de passe en `char[]` effacés après usage
- JPA paramétré (pas d'injection SQL)
- Audit de toutes les mutations (table `audit_logs`)
- Base de données chiffrée AES-256-CBC (H2 + CIPHER)
