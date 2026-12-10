-- ============================================================
-- Seed data for Argan Coopérative
-- Migration V13: Insert realistic test data
-- ============================================================

-- -----------------------------------------------------------
-- 1. Fournisseurs (suppliers)
-- -----------------------------------------------------------
INSERT INTO fournisseurs (id, nom, contact, telephone, email, adresse, ville, type_fournisseur, conditions_paiement, total_achats)
VALUES
('00000000-0000-0000-0000-000000000003', 'Coopérative Tafraout', 'Ibrahim Ait Ali', '0528123456', 'contact@tafrait.ma', 'Douar Tafraout, BP 45', 'Tafraout', 'MATIERE_PREMIERE', '30 jours fin de mois', 16000.00),
('00000000-0000-0000-0000-000000000004', 'Femmes Rurales Sud', 'Fatima Zahra', '0528234567', 'femmes.sud@email.ma', 'Aït Melloul, Route de Taroudant', 'Tiznit', 'MATIERE_PREMIERE', 'Comptant', 5000.00),
('00000000-0000-0000-0000-000000000005', 'Ferme Bio Atlas', 'Hassan Ouazzani', '0528345678', 'bio.atlas@email.ma', 'Zone Agricole d''Oulad Berhil', 'Taroudant', 'MATIERE_PREMIERE', '45 jours fin de mois', 0.00),
('00000000-0000-0000-0000-000000000006', 'Verre Plus SARL', 'Karim Bennis', '0522445566', 'verre.plus@email.ma', 'Zone Industrielle, Lot 12', 'Casablanca', 'EMBALLAGE', '30 jours', 3200.00),
('00000000-0000-0000-0000-000000000007', 'EmbalPak', 'Salma El Fassi', '0524334455', 'contact@embalpak.ma', 'Route de Safi, Km 5', 'Marrakech', 'EMBALLAGE', '30 jours fin de mois', 2500.00);

-- -----------------------------------------------------------
-- 2. Produits (products)
-- -----------------------------------------------------------
INSERT INTO produits (id, reference, nom_fr, nom_ar, categorie, unite, prix_vente, prix_revient, stock_actuel, stock_minimum, description)
VALUES
('00000000-0000-0000-0000-000000000008', 'HUA-250ML', 'Huile d''Argan Bio 250ml', 'زيت الأركان العضوي 250 مل', 'HUILE_ARGAN', 'BOUTEILLE', 250.00, 120.00, 45, 10, 'Huile d''argan biologique pressée à froid, conditionnée en bouteille verre 250ml'),
('00000000-0000-0000-0000-000000000009', 'CREM-VISG', 'Crème Visage Argan', 'كريم الوجه بالأركان', 'HUILE_BEAUTE', 'POT', 180.00, 80.00, 30, 5, 'Crème visage hydratante à base d''huile d''argan biologique'),
('00000000-0000-0000-0000-00000000000a', 'HMT-MONT', 'Herbes de Montagne', 'أعشاب جبلية', 'HERBES', 'SACHET', 45.00, 20.00, 100, 20, 'Mélange d''herbes aromatiques des montagnes de l''Anti-Atlas'),
('00000000-0000-0000-0000-00000000000b', 'SAV-ARGAN', 'Savon à l''Argan', 'صابون الأركان', 'HUILE_BEAUTE', 'PIECE', 60.00, 25.00, 80, 10, 'Savon artisanal enrichi à l''huile d''argan'),
('00000000-0000-0000-0000-00000000000c', 'HUA-100ML', 'Huile d''Argan 100ml', 'زيت الأركان 100 مل', 'HUILE_ARGAN', 'BOUTEILLE', 140.00, 65.00, 3, 10, 'Huile d''argan certifiée biologique, format économique 100ml'),
('00000000-0000-0000-0000-00000000000d', 'CAD-ARGAN', 'Panier Cadeau Argan', 'سلة هدايا الأركان', 'ACCESSOIRE', 'PANIER', 350.00, 180.00, 15, 5, 'Panier cadeau composé de produits sélectionnés de la coopérative');

-- -----------------------------------------------------------
-- 3. Matières Premières (raw materials)
-- -----------------------------------------------------------
INSERT INTO matieres_premieres (id, nom_fr, nom_ar, type_matiere, unite, prix_unitaire_moyen, stock_actuel, stock_minimum, fournisseur_principal_id)
VALUES
('00000000-0000-0000-0000-00000000000e', 'Amandes d''Argan', 'لوز الأركان', 'AMANDE', 'KG', 80.00, 200.00, 50.00, (SELECT id FROM fournisseurs WHERE nom = 'Coopérative Tafraout')),
('00000000-0000-0000-0000-00000000000f', 'Noix d''Argan', 'جوز الأركان', 'NOIX_ARGAN_ENTIERE', 'KG', 35.00, 500.00, 100.00, (SELECT id FROM fournisseurs WHERE nom = 'Coopérative Tafraout')),
('00000000-0000-0000-0000-000000000010', 'Herbes Aromatiques', 'أعشاب عطرية', 'PLANTE_MEDICINALE', 'KG', 25.00, 60.00, 20.00, (SELECT id FROM fournisseurs WHERE nom = 'Femmes Rurales Sud')),
('00000000-0000-0000-0000-000000000011', 'Amandes Douces', 'لوز حلو', 'AMANDE', 'KG', 90.00, 8.00, 20.00, (SELECT id FROM fournisseurs WHERE nom = 'Femmes Rurales Sud'));

-- -----------------------------------------------------------
-- 4. Emballages (packaging)
-- -----------------------------------------------------------
INSERT INTO emballages (id, nom_fr, nom_ar, type_emballage, unite, prix_unitaire_moyen, stock_actuel, stock_minimum, fournisseur_principal_id, dimensions)
VALUES
('00000000-0000-0000-0000-000000000012', 'Bouteille Verre 250ml', 'زجاجة زجاج 250 مل', 'BOUTEILLE_250ML', 'PIECE', 12.00, 200, 30, (SELECT id FROM fournisseurs WHERE nom = 'Verre Plus SARL'), '6x6x18cm'),
('00000000-0000-0000-0000-000000000013', 'Boîte Cadeau Moyenne', 'علبة هدايا متوسطة', 'BOITE_CARTON', 'PIECE', 25.00, 100, 20, (SELECT id FROM fournisseurs WHERE nom = 'EmbalPak'), '20x15x10cm'),
('00000000-0000-0000-0000-000000000014', 'Sac Kraft Personnalisé', 'كيس كرافت مخصص', 'SACHET', 'PIECE', 5.00, 15, 50, (SELECT id FROM fournisseurs WHERE nom = 'EmbalPak'), '30x20cm'),
('00000000-0000-0000-0000-000000000015', 'Bouteille Plastique 100ml', 'زجاجة بلاستيك 100 مل', 'BOUTEILLE_100ML', 'PIECE', 4.00, 500, 50, (SELECT id FROM fournisseurs WHERE nom = 'Verre Plus SARL'), '4x4x12cm');

-- -----------------------------------------------------------
-- 5. Travailleurs (workers)
-- -----------------------------------------------------------
INSERT INTO travailleurs (id, nom, prenom, cin, telephone, taux_journalier, tache_principale)
VALUES
('00000000-0000-0000-0000-000000000016', 'Zahra', 'Fatima', 'AB123456', '0612345678', 120.00, 'EXTRACTION'),
('00000000-0000-0000-0000-000000000017', 'El Mansouri', 'Amina', 'CD789012', '0623456789', 100.00, 'TRIAGE'),
('00000000-0000-0000-0000-000000000018', 'Ouaziz', 'Hassan', 'EF345678', '0634567890', 130.00, 'PRESSAGE'),
('00000000-0000-0000-0000-000000000019', 'Bennis', 'Khadija', 'GH901234', '0645678901', 110.00, 'CONDITIONNEMENT');

-- -----------------------------------------------------------
-- 6. Employés (employees)
-- -----------------------------------------------------------
INSERT INTO employes (id, nom, prenom, cin, telephone, email, poste, salaire_mensuel, date_embauche, cnss, departement)
VALUES
('00000000-0000-0000-0000-00000000001a', 'El Amrani', 'Mohamed', 'JK567890', '0656789012', 'mohamed@argancoop.ma', 'DIRECTRICE', 12000.00, '2024-01-01', 'CNSS001', 'Direction'),
('00000000-0000-0000-0000-00000000001b', 'Berrada', 'Nadia', 'LM123456', '0667890123', 'nadia@argancoop.ma', 'COMPTABLE', 8000.00, '2024-03-15', 'CNSS002', 'Finance'),
('00000000-0000-0000-0000-00000000001c', 'Tazi', 'Omar', 'OP789012', '0678901234', 'omar@argancoop.ma', 'COMMERCIALE', 7000.00, '2024-06-01', 'CNSS003', 'Commercial');

-- -----------------------------------------------------------
-- 7. Clients
-- -----------------------------------------------------------
INSERT INTO clients (id, nom, prenom, raison_sociale, type_client, telephone, email, ville, total_achats, nombre_commandes, premier_achat, dernier_achat)
VALUES
('00000000-0000-0000-0000-00000000001d', 'Benali', 'Ahmed', NULL, 'PARTICULIER', '0689012345', 'ahmed@email.ma', 'Casablanca', 630.00, 1, '2025-01-15 10:30:00', '2025-01-15 10:30:00'),
('00000000-0000-0000-0000-00000000001e', 'El Khatib', 'Sofia', 'Beauty Maroc', 'ENTREPRISE', '0690123456', 'sofia@beauty.ma', 'Rabat', 506.00, 1, '2025-01-20 14:00:00', '2025-01-20 14:00:00'),
('00000000-0000-0000-0000-00000000001f', 'El Fassi', 'Youssef', 'Argan Export SARL', 'GROSSISTE', '0611223344', 'youssef@export.ma', 'Marrakech', 445.00, 1, '2025-02-01 09:15:00', '2025-02-01 09:15:00'),
('00000000-0000-0000-0000-000000000020', 'Mouline', 'Leila', NULL, 'PARTICULIER', '0622334455', 'leila@email.ma', 'Agadir', 447.00, 1, '2025-03-10 11:45:00', '2025-03-10 11:45:00'),
('00000000-0000-0000-0000-000000000021', 'Ait Ali', 'Hicham', 'Coop Tiznit', 'ENTREPRISE', '0633445566', 'hicham@cooptiz.ma', 'Tiznit', 0.00, 0, NULL, NULL);

-- -----------------------------------------------------------
-- 8. Commandes et lignes de commande
-- -----------------------------------------------------------

-- Commande 1: Ahmed Benali (Particulier, Casablanca)
-- Lignes: HUA-250ML (250) + CAD-ARGAN (350) + HMT-MONT (45) = 645
-- Remise: 15.00, Net: 630.00
INSERT INTO commandes (id, numero, client_id, statut, date_commande, date_livraison, remise, frais_livraison, notes, cree_par)
VALUES (
    '00000000-0000-0000-0000-000000000022',
    'CMD-2025-001',
    (SELECT id FROM clients WHERE nom = 'Benali' AND prenom = 'Ahmed'),
    'LIVREE',
    '2025-01-15 10:30:00',
    '2025-01-20 14:00:00',
    15.00,
    0.00,
    'Commande livrée en bon état',
    (SELECT id FROM users WHERE username = 'admin')
);

INSERT INTO lignes_commande (id, commande_id, produit_id, nom_produit_snapshot, quantite, prix_unitaire, sous_total)
VALUES
('00000000-0000-0000-0000-000000000023', (SELECT id FROM commandes WHERE numero = 'CMD-2025-001'), (SELECT id FROM produits WHERE reference = 'HUA-250ML'), (SELECT nom_fr FROM produits WHERE reference = 'HUA-250ML'), 1, 250.00, 250.00),
('00000000-0000-0000-0000-000000000024', (SELECT id FROM commandes WHERE numero = 'CMD-2025-001'), (SELECT id FROM produits WHERE reference = 'CAD-ARGAN'), (SELECT nom_fr FROM produits WHERE reference = 'CAD-ARGAN'), 1, 350.00, 350.00),
('00000000-0000-0000-0000-000000000025', (SELECT id FROM commandes WHERE numero = 'CMD-2025-001'), (SELECT id FROM produits WHERE reference = 'HMT-MONT'), (SELECT nom_fr FROM produits WHERE reference = 'HMT-MONT'), 1, 45.00, 45.00);

-- Commande 2: Sofia El Khatib / Beauty Maroc (Entreprise, Rabat)
-- Lignes: 2x CREM-VISG (360) + HUA-100ML (140) = 500
-- Frais livraison: 6.00, Net: 506.00
INSERT INTO commandes (id, numero, client_id, statut, date_commande, date_livraison, remise, frais_livraison, notes, cree_par)
VALUES (
    '00000000-0000-0000-0000-000000000026',
    'CMD-2025-002',
    (SELECT id FROM clients WHERE nom = 'El Khatib' AND prenom = 'Sofia'),
    'LIVREE',
    '2025-01-20 14:00:00',
    '2025-01-27 10:00:00',
    0.00,
    6.00,
    'Livraison express Rabat',
    (SELECT id FROM users WHERE username = 'admin')
);

INSERT INTO lignes_commande (id, commande_id, produit_id, nom_produit_snapshot, quantite, prix_unitaire, sous_total)
VALUES
('00000000-0000-0000-0000-000000000027', (SELECT id FROM commandes WHERE numero = 'CMD-2025-002'), (SELECT id FROM produits WHERE reference = 'CREM-VISG'), (SELECT nom_fr FROM produits WHERE reference = 'CREM-VISG'), 2, 180.00, 360.00),
('00000000-0000-0000-0000-000000000028', (SELECT id FROM commandes WHERE numero = 'CMD-2025-002'), (SELECT id FROM produits WHERE reference = 'HUA-100ML'), (SELECT nom_fr FROM produits WHERE reference = 'HUA-100ML'), 1, 140.00, 140.00);

-- Commande 3: Youssef El Fassi / Argan Export SARL (Grossiste, Marrakech)
-- Lignes: HUA-250ML (250) + SAV-ARGAN (60) + HMT-MONT (45) + HUA-100ML (140) = 495
-- Remise: 50.00, Net: 445.00
INSERT INTO commandes (id, numero, client_id, statut, date_commande, date_livraison, remise, frais_livraison, notes, cree_par)
VALUES (
    '00000000-0000-0000-0000-000000000029',
    'CMD-2025-003',
    (SELECT id FROM clients WHERE nom = 'El Fassi' AND prenom = 'Youssef'),
    'LIVREE',
    '2025-02-01 09:15:00',
    '2025-02-08 16:00:00',
    50.00,
    0.00,
    'Remise commerciale 10% sur premier achat en gros',
    (SELECT id FROM users WHERE username = 'gestionnaire')
);

INSERT INTO lignes_commande (id, commande_id, produit_id, nom_produit_snapshot, quantite, prix_unitaire, sous_total)
VALUES
('00000000-0000-0000-0000-00000000002a', (SELECT id FROM commandes WHERE numero = 'CMD-2025-003'), (SELECT id FROM produits WHERE reference = 'HUA-250ML'), (SELECT nom_fr FROM produits WHERE reference = 'HUA-250ML'), 1, 250.00, 250.00),
('00000000-0000-0000-0000-00000000002b', (SELECT id FROM commandes WHERE numero = 'CMD-2025-003'), (SELECT id FROM produits WHERE reference = 'SAV-ARGAN'), (SELECT nom_fr FROM produits WHERE reference = 'SAV-ARGAN'), 1, 60.00, 60.00),
('00000000-0000-0000-0000-00000000002c', (SELECT id FROM commandes WHERE numero = 'CMD-2025-003'), (SELECT id FROM produits WHERE reference = 'HMT-MONT'), (SELECT nom_fr FROM produits WHERE reference = 'HMT-MONT'), 1, 45.00, 45.00),
('00000000-0000-0000-0000-00000000002d', (SELECT id FROM commandes WHERE numero = 'CMD-2025-003'), (SELECT id FROM produits WHERE reference = 'HUA-100ML'), (SELECT nom_fr FROM produits WHERE reference = 'HUA-100ML'), 1, 140.00, 140.00);

-- Commande 4: Leila Mouline (Particulier, Agadir) - En attente
-- Lignes: HUA-250ML (250) + CREM-VISG (180) + HMT-MONT (45) = 475
-- Remise: 28.00, Net: 447.00
INSERT INTO commandes (id, numero, client_id, statut, date_commande, date_livraison, remise, frais_livraison, notes, cree_par)
VALUES (
    '00000000-0000-0000-0000-00000000002e',
    'CMD-2025-004',
    (SELECT id FROM clients WHERE nom = 'Mouline' AND prenom = 'Leila'),
    'EN_ATTENTE',
    '2025-03-10 11:45:00',
    NULL,
    28.00,
    0.00,
    'En attente de confirmation de paiement',
    (SELECT id FROM users WHERE username = 'gestionnaire')
);

INSERT INTO lignes_commande (id, commande_id, produit_id, nom_produit_snapshot, quantite, prix_unitaire, sous_total)
VALUES
('00000000-0000-0000-0000-00000000002f', (SELECT id FROM commandes WHERE numero = 'CMD-2025-004'), (SELECT id FROM produits WHERE reference = 'HUA-250ML'), (SELECT nom_fr FROM produits WHERE reference = 'HUA-250ML'), 1, 250.00, 250.00),
('00000000-0000-0000-0000-000000000030', (SELECT id FROM commandes WHERE numero = 'CMD-2025-004'), (SELECT id FROM produits WHERE reference = 'CREM-VISG'), (SELECT nom_fr FROM produits WHERE reference = 'CREM-VISG'), 1, 180.00, 180.00),
('00000000-0000-0000-0000-000000000031', (SELECT id FROM commandes WHERE numero = 'CMD-2025-004'), (SELECT id FROM produits WHERE reference = 'HMT-MONT'), (SELECT nom_fr FROM produits WHERE reference = 'HMT-MONT'), 1, 45.00, 45.00);

-- -----------------------------------------------------------
-- 9. Audit logs (3 entries)
-- -----------------------------------------------------------
INSERT INTO audit_logs (id, user_id, action, entity_type, entity_id, old_value_json, new_value_json, details, timestamp)
VALUES
-- Admin crée le produit HUA-250ML
('00000000-0000-0000-0000-000000000032',
 CAST((SELECT id FROM users WHERE username = 'admin') AS VARCHAR),
 'CREATE',
 'PRODUIT',
 CAST((SELECT id FROM produits WHERE reference = 'HUA-250ML') AS VARCHAR),
 NULL,
 '{"reference":"HUA-250ML","nom_fr":"Huile d''Argan Bio 250ml","prix_vente":250.00}',
 'Création du produit Huile d''Argan Bio 250ml',
 '2025-01-10 09:00:00'),
-- Admin change le statut de la commande CMD-2025-001 de EN_ATTENTE à LIVREE
('00000000-0000-0000-0000-000000000033',
 CAST((SELECT id FROM users WHERE username = 'admin') AS VARCHAR),
 'UPDATE_STATUS',
 'COMMANDE',
 'CMD-2025-001',
 '{"statut":"EN_ATTENTE"}',
 '{"statut":"LIVREE"}',
 'Changement de statut de la commande CMD-2025-001 : EN_ATTENTE vers LIVREE',
 '2025-01-20 14:00:00'),
-- Gestionnaire crée le client Leila Mouline
('00000000-0000-0000-0000-000000000034',
 CAST((SELECT id FROM users WHERE username = 'gestionnaire') AS VARCHAR),
 'CREATE',
 'CLIENT',
 CAST((SELECT id FROM clients WHERE nom = 'Mouline' AND prenom = 'Leila') AS VARCHAR),
 NULL,
 '{"nom":"Mouline","prenom":"Leila","type":"PARTICULIER","ville":"Agadir"}',
 'Création du client Leila Mouline',
 '2025-03-10 11:45:00');

-- -----------------------------------------------------------
-- 10. Notifications (2 entries)
-- -----------------------------------------------------------
INSERT INTO notifications (id, type, titre, message, destinataire_id, lue, lien, created_at)
VALUES
-- Alerte stock bas pour Sac Kraft Personnalisé
('00000000-0000-0000-0000-000000000035',
 'STOCK_BAS',
 'Stock bas : Sac Kraft Personnalisé',
 'Le stock de Sac Kraft Personnalisé est de 15 unités, seuil minimum 50. Merci de commander auprès d''EmbalPak.',
 (SELECT id FROM users WHERE username = 'gestionnaire'),
 FALSE,
 '/emballages',
 '2025-03-15 08:00:00'),
-- Nouvelle commande créée
('00000000-0000-0000-0000-000000000036',
 'NOUVELLE_COMMANDE',
 'Nouvelle commande CMD-2025-004',
 'Une nouvelle commande de 447.00 DH a été créée par Leila Mouline (Agadir). En attente de traitement.',
 (SELECT id FROM users WHERE username = 'admin'),
 FALSE,
 '/commandes/CMD-2025-004',
 '2025-03-10 11:45:00');

-- -----------------------------------------------------------
-- 11. Additional users (agent + lecteur)
-- -----------------------------------------------------------
INSERT INTO users (id, username, email, password_hash, role, permissions, active)
VALUES
('00000000-0000-0000-0000-000000000037',
 'agent',
 'agent@argancoop.ma',
 'UjNDxE6KvgapXF+i3ZjKjNsInAG5sOE/Oq1l6TfuNoI=:0XuOA4TBHGsWmH1uDbKYm9jPvCJjhIuGsqebwZbjCHN5H0Ky8uA0/t5CJD1gwtZ6fVKaPfP8nSK/NX6c5RX7eA==',
 'AGENT',
 'PRODUIT_VIEW,COMMANDE_CREATE,CLIENT_CREATE,PRESENCE_MANAGE,STOCK_VIEW',
 TRUE),
('00000000-0000-0000-0000-000000000038',
 'lecteur',
 'lecteur@argancoop.ma',
 'r0tszAoJwENgOALbKUUeffmV03Z23n+34xGEfW55PdU=:cTH9FBHZTkBe87ZEpobMXMVYFm7c4HVg1mioy50t0/8lWvIIzxGF76FWJIQfQ1I9E4b2omysKiQbho2pJB7tvw==',
 'LECTEUR',
 'PRODUIT_VIEW,COMMANDE_VIEW,REPORT_VIEW,CLIENT_VIEW',
 TRUE);
