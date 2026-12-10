CREATE TABLE employes (
    id UUID PRIMARY KEY ,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    cin VARCHAR(20) UNIQUE,
    telephone VARCHAR(20),
    email VARCHAR(150),
    poste VARCHAR(30) NOT NULL,
    salaire_mensuel DECIMAL(10,2) NOT NULL,
    date_embauche DATE NOT NULL,
    cnss VARCHAR(20),
    departement VARCHAR(50),
    actif BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE TABLE fiches_paie (
    id UUID PRIMARY KEY ,
    employe_id UUID NOT NULL REFERENCES employes(id),
    mois INT NOT NULL,
    annee INT NOT NULL,
    salaire_base DECIMAL(10,2) NOT NULL,
    primes DECIMAL(10,2) DEFAULT 0,
    deductions DECIMAL(10,2) DEFAULT 0,
    salaire_net DECIMAL(10,2) NOT NULL,
    date_generation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    pdf_generer BOOLEAN DEFAULT FALSE,
    UNIQUE(employe_id, mois, annee)
);
