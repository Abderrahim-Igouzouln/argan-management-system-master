# Déploiement — ArganCoop

## Packaging natif avec jpackage

```bash
mvn clean package
mvn jpackage:build
```

Produit un installeur dans `target/dist/` :
- Windows : `.msi` ou `.exe`
- macOS : `.dmg`
- Linux : `.deb` ou `.rpm`

## Structure de déploiement

```
~/.argancoop/
├── data/
│   └── cooperative.mv.db.enc    # Base H2 chiffrée AES-256
├── logs/
│   └── app.log                   # Journal applicatif
├── backups/                      # Sauvegardes automatiques
├── keys/                         # Clés JWT (générées à l'install)
└── config/
    └── preferences.properties    # Préférences utilisateur
```

## Variables d'environnement (.env)

| Variable | Description |
|----------|-------------|
| DB_FILE_PASSWORD | Mot de passe fichier H2 |
| DB_ENCRYPTION_KEY | Clé AES-256 pour chiffrement base |
| JWT_SECRET | Clé secrète pour signature JWT |
| APP_SALT_HEX | Sel global pour dérivation de clés |
