# 🌿 ArganCoop — Gestion Professionnelle de Coopérative d'Argan

Application desktop de gestion complète pour coopératives marocaines productrices d'huile d'argan et produits dérivés.

## Stack Technique

| Composant | Version |
|-----------|---------|
| Java | 21 (LTS) |
| JavaFX | 21.0.2 |
| Spring Boot | 3.3.4 |
| Spring Security | 6.3.x |
| H2 Database | 2.2.x (chiffré AES-256) |
| Flyway | 10.x |
| MapStruct | 1.6.0 |
| Lombok | 1.18.32 |
| iText 7 | 7.2.6 |
| Apache POI | 5.3.0 |
| JJWT | 0.12.5 |
| Bouncy Castle | 1.78.1 |

## Architecture

Feature-Driven Clean Architecture avec 4 couches :

```
Presentation (JavaFX) → Application (Use Cases) → Domaine (Entities) → Données (JPA/Spring)
```

### 14 Modules Métier

1. **auth** — Authentification & Sessions (PBKDF2, JWT, RBAC)
2. **dashboard** — Tableau de bord & Statistiques
3. **produits** — Gestion des produits finis
4. **matieres** — Matières premières (amandes, noix d'argan, herbes)
5. **emballages** — Bouteilles, boîtes, étiquettes
6. **travailleurs** — RH journaliers + présences
7. **employes** — RH permanents + fiches de paie
8. **commandes** ★ — Gestion centrale des commandes multi-produits
9. **clients** — Base clients & historique
10. **fournisseurs** — Fournisseurs matières & emballages
11. **rapports** — Rapports PDF/Excel (ventes, stocks, RH, financier)
12. **admin** — Administration système, utilisateurs, audit logs
13. **notifications** — Centre de notifications & alertes stock
14. **parametres** — Préférences (thème, langue FR/AR, devise)

## Sécurité

- **PBKDF2WithHmacSHA512** (600 000 itérations) pour le hash des mots de passe
- **JWT (ES256)** pour la gestion de session
- **AES-256-GCM** pour le chiffrement des données sensibles
- **RBAC + ABAC** avec permissions granulaires
- **Audit Trail** AOP — toutes les mutations sont loggées
- **Verrouillage de compte** après 5 échecs de connexion
- **`char[]`** pour les mots de passe (effacement mémoire immédiat)

## Langues

- 🇫🇷 Français (par défaut)
- 🇸🇦 Arabe (RTL complet, commutation instantanée)

## Prérequis

- JDK 21+
- Maven 3.9+

## Installation & Démarrage

```bash
# 1. Cloner le projet
git clone https://github.com/argancoop/argancoop.git

# 2. Configurer l'environnement
cp .env.example .env
# Éditer .env avec vos secrets

# 3. Compiler
mvn clean install

# 4. Lancer l'application
mvn javafx:run

# 5. Packaging natif (optionnel)
mvn jpackage:build
```

## Identifiants par défaut (développement)

| Rôle | Utilisateur | Mot de passe |
|------|-------------|--------------|
| SUPER_ADMIN | admin | admin123 |
| MANAGER | gestionnaire | manager123 |

**⚠️ Changer les mots de passe en production !**

## Licence

Propriétaire — Coopérative Argan Maroc
