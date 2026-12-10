-- ============================================================
-- V22: Large seed data for Argan Coopérative
-- 50-100+ records per table for comprehensive testing
-- ============================================================
-- This migration adds substantial test data on top of V13.
-- Uses WHERE NOT EXISTS / unique references where applicable.

-- -----------------------------------------------------------
-- 1. Fournisseurs (10 new, total 15)
-- -----------------------------------------------------------
INSERT INTO fournisseurs (id, nom, contact, telephone, email, adresse, ville, type_fournisseur, conditions_paiement, total_achats)
VALUES
    ('00000000-0000-0000-0000-00000000003c', 'Cooperative Taroudant', 'Ahmed Bouchta', '0528445566', 'ahmed@taroudant.ma', 'Route d''Oulad Berhil, Km 12', 'Taroudant', 'MATIERE_PREMIERE', '60 jours fin de mois', 42000.0),
    ('00000000-0000-0000-0000-00000000003d', 'Ferme Tissint', 'Rachid El Alami', '0528556677', 'rachid@tissint.ma', 'Douar Tissint BP 23', 'Tata', 'MATIERE_PREMIERE', 'Comptant', 18000.0),
    ('00000000-0000-0000-0000-00000000003e', 'Agri-Bio Souss', 'Naima Ouazzani', '0528667788', 'naima@agribio.ma', 'Zone Agricole Ait Melloul', 'Agadir', 'MATIERE_PREMIERE', '30 jours', 6500.0),
    ('00000000-0000-0000-0000-00000000003f', 'Emballages Modernes', 'Younes Berrada', '0522112233', 'contact@embmoderne.ma', 'Lot Industriel Berrechid', 'Berrechid', 'EMBALLAGE', '45 jours fin de mois', 8800.0),
    ('00000000-0000-0000-0000-000000000040', 'Plastico Maroc', 'Fatima Zohra', '0522334455', 'fatima@plasticomaroc.ma', 'Zone Franche Tanger', 'Tanger', 'EMBALLAGE', '30 jours', 3400.0),
    ('00000000-0000-0000-0000-000000000041', 'Fourniture Agricole', 'Hassan Ait Ali', '0522778899', 'hassan@fournagri.ma', 'Route de Fes, Km 8', 'Meknes', 'MIXTE', 'Comptant', 1200.0),
    ('00000000-0000-0000-0000-000000000042', 'Cooperative Argan Tiznit', 'Mohamed Amenzou', '0522889900', 'contact@argantiznit.ma', 'Douar Amelne, BP 12', 'Tiznit', 'MATIERE_PREMIERE', '30 jours fin de mois', 15600.0),
    ('00000000-0000-0000-0000-000000000043', 'Verre Industriel', 'Khadija Bouazza', '0522001122', 'khadija@verreind.ma', 'Zone Industrielle Sidi Moumen', 'Casablanca', 'EMBALLAGE', '60 jours', 21000.0),
    ('00000000-0000-0000-0000-000000000044', 'Sachets & Emballages', 'Omar Tazi', '0522556677', 'omar@sachets.ma', 'Quartier Industriel Agadir', 'Agadir', 'EMBALLAGE', 'Comptant', 7200.0),
    ('00000000-0000-0000-0000-000000000045', 'Fournisseur General', 'Ali Bernoussi', '0522998877', 'ali@fournisseur.ma', 'Rue Mohammed V, N 45', 'Marrakech', 'MIXTE', '30 jours', 500.0)
;

-- -----------------------------------------------------------
-- 2. Produits (15 new, total 21)
-- -----------------------------------------------------------
INSERT INTO produits (id, reference, nom_fr, nom_ar, categorie, unite, prix_vente, prix_revient, stock_actuel, stock_minimum, description)
VALUES
    ('00000000-0000-0000-0000-000000000046', 'ARG-ORG-500', 'Huile d''Argan Bio 500ml', 'زيت الأركان العضوي 500 مل', 'HUILE_ARGAN', 'BOUTEILLE', 450.0, 200.0, 22, 5, 'Huile d''argan biologique grand format 500ml'),
    ('00000000-0000-0000-0000-000000000047', 'ARG-ORG-1L', 'Huile d''Argan Bio 1L', 'زيت الأركان العضوي 1 لتر', 'HUILE_ARGAN', 'BOUTEILLE', 800.0, 350.0, 10, 3, 'Huile d''argan biologique format familial 1L'),
    ('00000000-0000-0000-0000-000000000048', 'CR-MAIN', 'Crème Mains Argan', 'كريم اليدين بالأركان', 'HUILE_BEAUTE', 'TUBE', 95.0, 42.0, 55, 10, 'Crème mains nourrissante à l''huile d''argan'),
    ('00000000-0000-0000-0000-000000000049', 'SH-ARGAN', 'Shampoing Argan', 'شامبو الأركان', 'HUILE_BEAUTE', 'FLACON', 120.0, 55.0, 38, 10, 'Shampoing fortifiant à l''huile d''argan'),
    ('00000000-0000-0000-0000-00000000004a', 'GEL-DOUCHE', 'Gel Douche Argan', 'جل استحمام بالأركان', 'HUILE_BEAUTE', 'FLACON', 85.0, 38.0, 70, 15, 'Gel douche doux à l''huile d''argan'),
    ('00000000-0000-0000-0000-00000000004b', 'TIS-THYM', 'Thym du Souss', 'زعتر سوسي', 'HERBES', 'SACHET', 35.0, 15.0, 120, 30, 'Thym sauvage des montagnes du Souss'),
    ('00000000-0000-0000-0000-00000000004c', 'TIS-ROMARIN', 'Romarin Bio', 'إكليل الجبل', 'HERBES', 'SACHET', 38.0, 16.0, 90, 25, 'Romarin biologique de l''Anti-Atlas'),
    ('00000000-0000-0000-0000-00000000004d', 'TIS-MENTHE', 'Menthe Poivrée', 'نعناع', 'HERBES', 'SACHET', 30.0, 12.0, 150, 30, 'Menthe poivrée séchée'),
    ('00000000-0000-0000-0000-00000000004e', 'SAV-LAVANDE', 'Savon Lavande', 'صابون الخزامى', 'HUILE_BEAUTE', 'PIECE', 55.0, 22.0, 110, 15, 'Savon artisanal à la lavande'),
    ('00000000-0000-0000-0000-00000000004f', 'SAV-MIEL', 'Savon Miel Argan', 'صابون العسل والأركان', 'HUILE_BEAUTE', 'PIECE', 65.0, 28.0, 75, 10, 'Savon au miel et à l''huile d''argan'),
    ('00000000-0000-0000-0000-000000000050', 'HUILE-CORPS', 'Huile de Corps Argan', 'زيت الجسم بالأركان', 'HUILE_BEAUTE', 'FLACON', 160.0, 72.0, 42, 8, 'Huile corporelle hydratante'),
    ('00000000-0000-0000-0000-000000000051', 'ARG-CAPIL', 'Huile Capillaire Argan', 'زيت الشعر بالأركان', 'HUILE_BEAUTE', 'FLACON', 130.0, 58.0, 50, 10, 'Huile capillaire nourrissante'),
    ('00000000-0000-0000-0000-000000000052', 'PAN-DECOUV', 'Panier Découverte', 'سلة اكتشاف', 'ACCESSOIRE', 'PANIER', 280.0, 140.0, 25, 5, 'Panier découverte 4 produits'),
    ('00000000-0000-0000-0000-000000000053', 'ARG-COSM-SET', 'Coffret Cosmétique Argan', 'مجموعة مستحضرات الأركان', 'ACCESSOIRE', 'COFFRET', 520.0, 260.0, 18, 5, 'Coffret cadeau cosmétique complet'),
    ('00000000-0000-0000-0000-000000000054', 'HUILE-BIO-MINI', 'Huile d''Argan Bio 50ml', 'زيت الأركان العضوي 50 مل', 'HUILE_ARGAN', 'BOUTEILLE', 80.0, 38.0, 5, 10, 'Huile d''argan biologique format mini')
;

-- -----------------------------------------------------------
-- 3. Matières Premières (8 new, total 12)
-- -----------------------------------------------------------
INSERT INTO matieres_premieres (id, nom_fr, nom_ar, type_matiere, unite, prix_unitaire_moyen, stock_actuel, stock_minimum)
VALUES
    ('00000000-0000-0000-0000-000000000055', 'Noix d''Argan Grillees', 'جوز الأركان المحمص', 'AMANDE', 'KG', 42.0, 300.0, 80.0),
    ('00000000-0000-0000-0000-000000000056', 'Pulpe d''Argan', 'لب الأركان', 'PULPE', 'KG', 15.0, 400.0, 50.0),
    ('00000000-0000-0000-0000-000000000057', 'Feuilles de Romarin', 'أوراق إكليل الجبل', 'PLANTE_MEDICINALE', 'KG', 18.0, 120.0, 30.0),
    ('00000000-0000-0000-0000-000000000058', 'Fleurs de Lavande', 'زهر الخزامى', 'PLANTE_MEDICINALE', 'KG', 45.0, 30.0, 10.0),
    ('00000000-0000-0000-0000-000000000059', 'Feuilles de Menthe', 'أوراق النعناع', 'PLANTE_MEDICINALE', 'KG', 20.0, 80.0, 20.0),
    ('00000000-0000-0000-0000-00000000005a', 'Amandes de Noix', 'لوز الجوز', 'AMANDE', 'KG', 120.0, 45.0, 15.0),
    ('00000000-0000-0000-0000-00000000005b', 'Huile de Support (Jojoba)', 'زيت الجوجوبا', 'AUTRE', 'LITRE', 60.0, 15.0, 5.0),
    ('00000000-0000-0000-0000-00000000005c', 'Cire d''Abeille', 'شمع العسل', 'AUTRE', 'KG', 35.0, 25.0, 5.0)
;

-- -----------------------------------------------------------
-- 4. Emballages (8 new, total 12)
-- -----------------------------------------------------------
INSERT INTO emballages (id, nom_fr, nom_ar, type_emballage, unite, prix_unitaire_moyen, stock_actuel, stock_minimum, dimensions)
VALUES
    ('00000000-0000-0000-0000-00000000005d', 'Flacon Pompette 100ml', 'قنينة مضخة 100 مل', 'FLACON', 'PIECE', 3.5, 350, 50, NULL),
    ('00000000-0000-0000-0000-00000000005e', 'Pot Verre 200ml', 'مرطبان زجاج 200 مل', 'POT_VERRE', 'PIECE', 8.0, 180, 30, NULL),
    ('00000000-0000-0000-0000-00000000005f', 'Boite Carton Petite', 'علبة كرتون صغيرة', 'BOITE_CARTON', 'PIECE', 6.0, 400, 60, NULL),
    ('00000000-0000-0000-0000-000000000060', 'Boite Carton Grande', 'علبة كرتون كبيرة', 'BOITE_CARTON', 'PIECE', 15.0, 150, 30, NULL),
    ('00000000-0000-0000-0000-000000000061', 'Sachet Kraft Simple', 'كيس كرافت عادي', 'SACHET', 'PIECE', 2.5, 10, 50, NULL),
    ('00000000-0000-0000-0000-000000000062', 'Bouteille Verre 500ml', 'زجاجة زجاج 500 مل', 'BOUTEILLE_500ML', 'PIECE', 18.0, 90, 20, NULL),
    ('00000000-0000-0000-0000-000000000063', 'Ruban & Etiquette', 'شريط وملصق', 'ACCESSOIRE', 'PIECE', 1.5, 600, 100, NULL),
    ('00000000-0000-0000-0000-000000000064', 'Film Retractable', 'غلاف منكمش', 'EMBALLAGE', 'ROULEAU', 45.0, 40, 10, NULL)
;

-- -----------------------------------------------------------
-- 5. Travailleurs (10 new, total 14)
-- -----------------------------------------------------------
INSERT INTO travailleurs (id, nom, prenom, cin, telephone, taux_journalier, tache_principale)
VALUES
    ('00000000-0000-0000-0000-000000000065', 'Ait Baamrane', 'Mina', 'IJ901234', '0678901234', 110.0, 'TRIAGE'),
    ('00000000-0000-0000-0000-000000000066', 'El Houari', 'Said', 'JK567890', '0689012345', 140.0, 'PRESSAGE'),
    ('00000000-0000-0000-0000-000000000067', 'Boujettou', 'Fatima', 'LM123456', '0690123456', 100.0, 'EXTRACTION'),
    ('00000000-0000-0000-0000-000000000068', 'Alami', 'Hassan', 'OP789012', '0611223344', 120.0, 'CONDITIONNEMENT'),
    ('00000000-0000-0000-0000-000000000069', 'Touimi', 'Khadija', 'QR345678', '0622334455', 95.0, 'TRIAGE'),
    ('00000000-0000-0000-0000-00000000006a', 'Sbihi', 'Mariam', 'ST901234', '0633445566', 130.0, 'EXTRACTION'),
    ('00000000-0000-0000-0000-00000000006b', 'Raji', 'Ahmed', 'UV567890', '0644556677', 115.0, 'PRESSAGE'),
    ('00000000-0000-0000-0000-00000000006c', 'Ghazali', 'Nadia', 'WX123456', '0655667788', 105.0, 'CONDITIONNEMENT'),
    ('00000000-0000-0000-0000-00000000006d', 'Zaim', 'Youssef', 'YZ789012', '0666778899', 125.0, 'EXTRACTION'),
    ('00000000-0000-0000-0000-00000000006e', 'Kabbaj', 'Leila', 'AB345678', '0677889900', 95.0, 'TRIAGE')
;

-- -----------------------------------------------------------
-- 6. Employés (6 new, total 9)
-- -----------------------------------------------------------
INSERT INTO employes (id, nom, prenom, cin, telephone, email, poste, salaire_mensuel, date_embauche, cnss, departement)
VALUES
    ('00000000-0000-0000-0000-00000000006f', 'El Idrissi', 'Karim', 'JK111222', '0655112233', 'karim@argancoop.ma', 'DIRECTRICE', 15000.0, '2024-01-01', 'CNSS010', 'Direction'),
    ('00000000-0000-0000-0000-000000000070', 'Benchekroun', 'Samir', 'LM333444', '0655223344', 'samir@argancoop.ma', 'COMPTABLE', 9000.0, '2024-02-01', 'CNSS011', 'Finance'),
    ('00000000-0000-0000-0000-000000000071', 'El Ouafi', 'Najat', 'OP555666', '0655334455', 'najat@argancoop.ma', 'COMMERCIALE', 7500.0, '2024-03-01', 'CNSS012', 'Commercial'),
    ('00000000-0000-0000-0000-000000000072', 'Hamidi', 'Reda', 'QR777888', '0655445566', 'reda@argancoop.ma', 'ACHETEUR', 8000.0, '2024-04-01', 'CNSS013', 'Achats'),
    ('00000000-0000-0000-0000-000000000073', 'Bennani', 'Salma', 'ST999000', '0655556677', 'salma@argancoop.ma', 'SUIVI_QUALITE', 7000.0, '2024-05-01', 'CNSS014', 'Qualite'),
    ('00000000-0000-0000-0000-000000000074', 'Lahlou', 'Kamal', 'UV111222', '0655667788', 'kamal@argancoop.ma', 'LOGISTICIEN', 6500.0, '2024-06-01', 'CNSS015', 'Logistique')
;

-- -----------------------------------------------------------
-- 7. Clients (15 new, total 20)
-- -----------------------------------------------------------
INSERT INTO clients (id, nom, prenom, type_client, telephone, email, ville, pays, total_achats, nombre_commandes)
VALUES
    ('00000000-0000-0000-0000-000000000075', 'El Amrani', 'Khalid', 'Particulier', '0688776655', 'khalid@email.ma', 'Casablanca', 'Maroc', 0, 0),
    ('00000000-0000-0000-0000-000000000076', 'Berrada', 'Sara', 'ENTREPRISE', '0699887766', 'sara@entreprise.ma', 'Rabat', 'Maroc', 0, 0),
    ('00000000-0000-0000-0000-000000000077', 'Tazi', 'Hicham', 'GROSSISTE', '0611886655', 'hicham@gros.ma', 'Marrakech', 'Maroc', 0, 0),
    ('00000000-0000-0000-0000-000000000078', 'Mouline', 'Rachid', 'Particulier', '0622997744', 'rachid@email.ma', 'Fes', 'Maroc', 0, 0),
    ('00000000-0000-0000-0000-000000000079', 'El Fassi', 'Nawal', 'Particulier', '0633778822', 'nawal@email.ma', 'Tanger', 'Maroc', 0, 0),
    ('00000000-0000-0000-0000-00000000007a', 'Benjelloun', 'Othmane', 'Particulier', '0644553311', 'othmane@email.ma', 'Oujda', 'Maroc', 0, 0),
    ('00000000-0000-0000-0000-00000000007b', 'Guessous', 'Houda', 'Particulier', '0655112233', 'houda@email.ma', 'Agadir', 'Maroc', 0, 0),
    ('00000000-0000-0000-0000-00000000007c', 'Ait Ali', 'Driss', 'ENTREPRISE', '0666778899', 'driss@coophuile.ma', 'Tiznit', 'Maroc', 0, 0),
    ('00000000-0000-0000-0000-00000000007d', 'El Khayat', 'Samira', 'Particulier', '0677889900', 'samira@email.ma', 'Meknes', 'Maroc', 0, 0),
    ('00000000-0000-0000-0000-00000000007e', 'bni Lazaar', 'Abdelkader', 'GROSSISTE', '0688991100', 'abdelkader@export.ma', 'Laayoune', 'Maroc', 0, 0),
    ('00000000-0000-0000-0000-00000000007f', 'Rahmani', 'Imane', 'Particulier', '0699002211', 'imane@email.ma', 'Kenitra', 'Maroc', 0, 0),
    ('00000000-0000-0000-0000-000000000080', 'Chaouni', 'Tarik', 'PARTICULIER', '0611223344', 'tarik@email.ma', 'El Jadida', 'Maroc', 0, 0),
    ('00000000-0000-0000-0000-000000000081', 'kabbaj', 'Nezha', 'Particulier', '0622334455', 'nezha@email.ma', 'Safi', 'Maroc', 0, 0),
    ('00000000-0000-0000-0000-000000000082', 'Zerhouni', 'Moustafa', 'GROSSISTE', '0633445566', 'moustafa@distrib.ma', 'Casablanca', 'Maroc', 0, 0),
    ('00000000-0000-0000-0000-000000000083', 'Boughaleb', 'Hind', 'Particulier', '0644556677', 'hind@email.ma', 'Tetouan', 'Maroc', 0, 0)
;

-- -----------------------------------------------------------
-- 8. Commandes (10 new, total 14) + Lignes (25 lines)
-- -----------------------------------------------------------

-- Commande CMD-2025-005 - El Amrani Khalid
INSERT INTO commandes (id, numero, client_id, statut, date_commande, date_livraison, remise, frais_livraison, notes, cree_par, mode_paiement, statut_paiement)
SELECT '00000000-0000-0000-0000-000000000043', 'CMD-2025-005', c.id, 'LIVREE', '2025-02-03 10:00:00', '2025-02-10 15:00:00', 0, 15, 'Commande générée automatiquement V22', u.id, 'CARTE_BANCAIRE', 'PAYE'
FROM clients c, users u
WHERE c.nom = 'El Amrani' AND c.prenom = 'Khalid' AND u.username = 'admin';

INSERT INTO lignes_commande (id, commande_id, produit_id, nom_produit_snapshot, quantite, prix_unitaire, sous_total)
SELECT '00000000-0000-0000-0000-000000000044', cmd.id, p.id, p.nom_fr, 3, 450.0, 1350.0
FROM commandes cmd, produits p
WHERE cmd.numero = 'CMD-2025-005' AND p.reference = 'ARG-ORG-500';

INSERT INTO lignes_commande (id, commande_id, produit_id, nom_produit_snapshot, quantite, prix_unitaire, sous_total)
SELECT '00000000-0000-0000-0000-000000000045', cmd.id, p.id, p.nom_fr, 2, 130.0, 260.0
FROM commandes cmd, produits p
WHERE cmd.numero = 'CMD-2025-005' AND p.reference = 'ARG-CAPIL';

UPDATE clients SET
    nombre_commandes = COALESCE(nombre_commandes, 0) + 1,
    dernier_achat = '2025-02-03 10:00:00',
    premier_achat = COALESCE(premier_achat, '2025-02-03 10:00:00')
WHERE id = (SELECT c.id FROM clients c, commandes cmd WHERE cmd.numero = 'CMD-2025-005' AND c.nom = 'El Amrani' AND c.prenom = 'Khalid');

-- Commande CMD-2025-006 - Berrada Sara
INSERT INTO commandes (id, numero, client_id, statut, date_commande, date_livraison, remise, frais_livraison, notes, cree_par, mode_paiement, statut_paiement)
SELECT '00000000-0000-0000-0000-000000000046', 'CMD-2025-006', c.id, 'LIVREE', '2025-01-26 10:00:00', '2025-01-31 15:00:00', 20, 0, 'Commande générée automatiquement V22', u.id, 'VIREMENT', 'PAYE'
FROM clients c, users u
WHERE c.nom = 'Berrada' AND c.prenom = 'Sara' AND u.username = 'admin';

INSERT INTO lignes_commande (id, commande_id, produit_id, nom_produit_snapshot, quantite, prix_unitaire, sous_total)
SELECT '00000000-0000-0000-0000-000000000047', cmd.id, p.id, p.nom_fr, 1, 95.0, 95.0
FROM commandes cmd, produits p
WHERE cmd.numero = 'CMD-2025-006' AND p.reference = 'CR-MAIN';

INSERT INTO lignes_commande (id, commande_id, produit_id, nom_produit_snapshot, quantite, prix_unitaire, sous_total)
SELECT '00000000-0000-0000-0000-000000000048', cmd.id, p.id, p.nom_fr, 5, 130.0, 650.0
FROM commandes cmd, produits p
WHERE cmd.numero = 'CMD-2025-006' AND p.reference = 'ARG-CAPIL';

UPDATE clients SET
    nombre_commandes = COALESCE(nombre_commandes, 0) + 1,
    dernier_achat = '2025-01-26 10:00:00',
    premier_achat = COALESCE(premier_achat, '2025-01-26 10:00:00')
WHERE id = (SELECT c.id FROM clients c, commandes cmd WHERE cmd.numero = 'CMD-2025-006' AND c.nom = 'Berrada' AND c.prenom = 'Sara');

-- Commande CMD-2025-007 - Tazi Hicham
INSERT INTO commandes (id, numero, client_id, statut, date_commande, date_livraison, remise, frais_livraison, notes, cree_par, mode_paiement, statut_paiement)
SELECT '00000000-0000-0000-0000-000000000049', 'CMD-2025-007', c.id, 'LIVREE', '2025-01-21 10:00:00', '2025-01-28 15:00:00', 10, 0, 'Commande générée automatiquement V22', u.id, 'CHEQUE', 'PAYE'
FROM clients c, users u
WHERE c.nom = 'Tazi' AND c.prenom = 'Hicham' AND u.username = 'admin';

INSERT INTO lignes_commande (id, commande_id, produit_id, nom_produit_snapshot, quantite, prix_unitaire, sous_total)
SELECT '00000000-0000-0000-0000-00000000004a', cmd.id, p.id, p.nom_fr, 1, 65.0, 65.0
FROM commandes cmd, produits p
WHERE cmd.numero = 'CMD-2025-007' AND p.reference = 'SAV-MIEL';

INSERT INTO lignes_commande (id, commande_id, produit_id, nom_produit_snapshot, quantite, prix_unitaire, sous_total)
SELECT '00000000-0000-0000-0000-00000000004b', cmd.id, p.id, p.nom_fr, 1, 38.0, 38.0
FROM commandes cmd, produits p
WHERE cmd.numero = 'CMD-2025-007' AND p.reference = 'TIS-ROMARIN';

UPDATE clients SET
    nombre_commandes = COALESCE(nombre_commandes, 0) + 1,
    dernier_achat = '2025-01-21 10:00:00',
    premier_achat = COALESCE(premier_achat, '2025-01-21 10:00:00')
WHERE id = (SELECT c.id FROM clients c, commandes cmd WHERE cmd.numero = 'CMD-2025-007' AND c.nom = 'Tazi' AND c.prenom = 'Hicham');

-- Commande CMD-2025-008 - Mouline Rachid
INSERT INTO commandes (id, numero, client_id, statut, date_commande, date_livraison, remise, frais_livraison, notes, cree_par, mode_paiement, statut_paiement)
SELECT '00000000-0000-0000-0000-00000000004c', 'CMD-2025-008', c.id, 'EN_ATTENTE', '2025-01-16 10:00:00', NULL, 5, 0, 'Commande générée automatiquement V22', u.id, 'ESPECES', 'EN_ATTENTE'
FROM clients c, users u
WHERE c.nom = 'Mouline' AND c.prenom = 'Rachid' AND u.username = 'admin';

INSERT INTO lignes_commande (id, commande_id, produit_id, nom_produit_snapshot, quantite, prix_unitaire, sous_total)
SELECT '00000000-0000-0000-0000-00000000004d', cmd.id, p.id, p.nom_fr, 5, 120.0, 600.0
FROM commandes cmd, produits p
WHERE cmd.numero = 'CMD-2025-008' AND p.reference = 'SH-ARGAN';

INSERT INTO lignes_commande (id, commande_id, produit_id, nom_produit_snapshot, quantite, prix_unitaire, sous_total)
SELECT '00000000-0000-0000-0000-00000000004e', cmd.id, p.id, p.nom_fr, 5, 80.0, 400.0
FROM commandes cmd, produits p
WHERE cmd.numero = 'CMD-2025-008' AND p.reference = 'HUILE-BIO-MINI';

UPDATE clients SET
    nombre_commandes = COALESCE(nombre_commandes, 0) + 1,
    dernier_achat = '2025-01-16 10:00:00',
    premier_achat = COALESCE(premier_achat, '2025-01-16 10:00:00')
WHERE id = (SELECT c.id FROM clients c, commandes cmd WHERE cmd.numero = 'CMD-2025-008' AND c.nom = 'Mouline' AND c.prenom = 'Rachid');

-- Commande CMD-2025-009 - El Fassi Nawal
INSERT INTO commandes (id, numero, client_id, statut, date_commande, date_livraison, remise, frais_livraison, notes, cree_par, mode_paiement, statut_paiement)
SELECT '00000000-0000-0000-0000-00000000004f', 'CMD-2025-009', c.id, 'LIVREE', '2025-01-11 10:00:00', NULL, 0, 0, 'Commande générée automatiquement V22', u.id, 'CARTE_BANCAIRE', 'EN_ATTENTE'
FROM clients c, users u
WHERE c.nom = 'El Fassi' AND c.prenom = 'Nawal' AND u.username = 'admin';

INSERT INTO lignes_commande (id, commande_id, produit_id, nom_produit_snapshot, quantite, prix_unitaire, sous_total)
SELECT '00000000-0000-0000-0000-000000000050', cmd.id, p.id, p.nom_fr, 5, 55.0, 275.0
FROM commandes cmd, produits p
WHERE cmd.numero = 'CMD-2025-009' AND p.reference = 'SAV-LAVANDE';

INSERT INTO lignes_commande (id, commande_id, produit_id, nom_produit_snapshot, quantite, prix_unitaire, sous_total)
SELECT '00000000-0000-0000-0000-000000000051', cmd.id, p.id, p.nom_fr, 4, 120.0, 480.0
FROM commandes cmd, produits p
WHERE cmd.numero = 'CMD-2025-009' AND p.reference = 'SH-ARGAN';

UPDATE clients SET
    nombre_commandes = COALESCE(nombre_commandes, 0) + 1,
    dernier_achat = '2025-01-11 10:00:00',
    premier_achat = COALESCE(premier_achat, '2025-01-11 10:00:00')
WHERE id = (SELECT c.id FROM clients c, commandes cmd WHERE cmd.numero = 'CMD-2025-009' AND c.nom = 'El Fassi' AND c.prenom = 'Nawal');

-- Commande CMD-2025-010 - Benjelloun Othmane
INSERT INTO commandes (id, numero, client_id, statut, date_commande, date_livraison, remise, frais_livraison, notes, cree_par, mode_paiement, statut_paiement)
SELECT '00000000-0000-0000-0000-000000000052', 'CMD-2025-010', c.id, 'LIVREE', '2025-02-08 10:00:00', '2025-02-15 15:00:00', 0, 12, 'Commande générée automatiquement V22', u.id, 'ESPECES', 'PAYE'
FROM clients c, users u
WHERE c.nom = 'Benjelloun' AND c.prenom = 'Othmane' AND u.username = 'admin';

INSERT INTO lignes_commande (id, commande_id, produit_id, nom_produit_snapshot, quantite, prix_unitaire, sous_total)
SELECT '00000000-0000-0000-0000-000000000053', cmd.id, p.id, p.nom_fr, 3, 30.0, 90.0
FROM commandes cmd, produits p
WHERE cmd.numero = 'CMD-2025-010' AND p.reference = 'TIS-MENTHE';

INSERT INTO lignes_commande (id, commande_id, produit_id, nom_produit_snapshot, quantite, prix_unitaire, sous_total)
SELECT '00000000-0000-0000-0000-000000000054', cmd.id, p.id, p.nom_fr, 1, 65.0, 65.0
FROM commandes cmd, produits p
WHERE cmd.numero = 'CMD-2025-010' AND p.reference = 'SAV-MIEL';

UPDATE clients SET
    nombre_commandes = COALESCE(nombre_commandes, 0) + 1,
    dernier_achat = '2025-02-08 10:00:00',
    premier_achat = COALESCE(premier_achat, '2025-02-08 10:00:00')
WHERE id = (SELECT c.id FROM clients c, commandes cmd WHERE cmd.numero = 'CMD-2025-010' AND c.nom = 'Benjelloun' AND c.prenom = 'Othmane');

-- Commande CMD-2025-011 - Guessous Houda
INSERT INTO commandes (id, numero, client_id, statut, date_commande, date_livraison, remise, frais_livraison, notes, cree_par, mode_paiement, statut_paiement)
SELECT '00000000-0000-0000-0000-000000000055', 'CMD-2025-011', c.id, 'EN_ATTENTE', '2025-01-06 10:00:00', NULL, 8, 0, 'Commande générée automatiquement V22', u.id, 'CARTE_BANCAIRE', 'EN_ATTENTE'
FROM clients c, users u
WHERE c.nom = 'Guessous' AND c.prenom = 'Houda' AND u.username = 'admin';

INSERT INTO lignes_commande (id, commande_id, produit_id, nom_produit_snapshot, quantite, prix_unitaire, sous_total)
SELECT '00000000-0000-0000-0000-000000000056', cmd.id, p.id, p.nom_fr, 3, 130.0, 390.0
FROM commandes cmd, produits p
WHERE cmd.numero = 'CMD-2025-011' AND p.reference = 'ARG-CAPIL';

INSERT INTO lignes_commande (id, commande_id, produit_id, nom_produit_snapshot, quantite, prix_unitaire, sous_total)
SELECT '00000000-0000-0000-0000-000000000057', cmd.id, p.id, p.nom_fr, 3, 38.0, 114.0
FROM commandes cmd, produits p
WHERE cmd.numero = 'CMD-2025-011' AND p.reference = 'TIS-ROMARIN';

UPDATE clients SET
    nombre_commandes = COALESCE(nombre_commandes, 0) + 1,
    dernier_achat = '2025-01-06 10:00:00',
    premier_achat = COALESCE(premier_achat, '2025-01-06 10:00:00')
WHERE id = (SELECT c.id FROM clients c, commandes cmd WHERE cmd.numero = 'CMD-2025-011' AND c.nom = 'Guessous' AND c.prenom = 'Houda');

-- Commande CMD-2025-012 - Ait Ali Driss
INSERT INTO commandes (id, numero, client_id, statut, date_commande, date_livraison, remise, frais_livraison, notes, cree_par, mode_paiement, statut_paiement)
SELECT '00000000-0000-0000-0000-000000000058', 'CMD-2025-012', c.id, 'LIVREE', '2025-02-13 10:00:00', '2025-02-20 15:00:00', 50, 0, 'Commande générée automatiquement V22', u.id, 'VIREMENT', 'PAYE'
FROM clients c, users u
WHERE c.nom = 'Ait Ali' AND c.prenom = 'Driss' AND u.username = 'admin';

INSERT INTO lignes_commande (id, commande_id, produit_id, nom_produit_snapshot, quantite, prix_unitaire, sous_total)
SELECT '00000000-0000-0000-0000-000000000059', cmd.id, p.id, p.nom_fr, 3, 120.0, 360.0
FROM commandes cmd, produits p
WHERE cmd.numero = 'CMD-2025-012' AND p.reference = 'SH-ARGAN';

INSERT INTO lignes_commande (id, commande_id, produit_id, nom_produit_snapshot, quantite, prix_unitaire, sous_total)
SELECT '00000000-0000-0000-0000-00000000005a', cmd.id, p.id, p.nom_fr, 1, 280.0, 280.0
FROM commandes cmd, produits p
WHERE cmd.numero = 'CMD-2025-012' AND p.reference = 'PAN-DECOUV';

UPDATE clients SET
    nombre_commandes = COALESCE(nombre_commandes, 0) + 1,
    dernier_achat = '2025-02-13 10:00:00',
    premier_achat = COALESCE(premier_achat, '2025-02-13 10:00:00')
WHERE id = (SELECT c.id FROM clients c, commandes cmd WHERE cmd.numero = 'CMD-2025-012' AND c.nom = 'Ait Ali' AND c.prenom = 'Driss');

-- Commande CMD-2025-013 - El Khayat Samira
INSERT INTO commandes (id, numero, client_id, statut, date_commande, date_livraison, remise, frais_livraison, notes, cree_par, mode_paiement, statut_paiement)
SELECT '00000000-0000-0000-0000-00000000005b', 'CMD-2025-013', c.id, 'LIVREE', '2025-01-19 10:00:00', NULL, 0, 0, 'Commande générée automatiquement V22', u.id, 'ESPECES', 'EN_ATTENTE'
FROM clients c, users u
WHERE c.nom = 'El Khayat' AND c.prenom = 'Samira' AND u.username = 'admin';

INSERT INTO lignes_commande (id, commande_id, produit_id, nom_produit_snapshot, quantite, prix_unitaire, sous_total)
SELECT '00000000-0000-0000-0000-00000000005c', cmd.id, p.id, p.nom_fr, 3, 38.0, 114.0
FROM commandes cmd, produits p
WHERE cmd.numero = 'CMD-2025-013' AND p.reference = 'TIS-ROMARIN';

INSERT INTO lignes_commande (id, commande_id, produit_id, nom_produit_snapshot, quantite, prix_unitaire, sous_total)
SELECT '00000000-0000-0000-0000-00000000005d', cmd.id, p.id, p.nom_fr, 3, 800.0, 2400.0
FROM commandes cmd, produits p
WHERE cmd.numero = 'CMD-2025-013' AND p.reference = 'ARG-ORG-1L';

UPDATE clients SET
    nombre_commandes = COALESCE(nombre_commandes, 0) + 1,
    dernier_achat = '2025-01-19 10:00:00',
    premier_achat = COALESCE(premier_achat, '2025-01-19 10:00:00')
WHERE id = (SELECT c.id FROM clients c, commandes cmd WHERE cmd.numero = 'CMD-2025-013' AND c.nom = 'El Khayat' AND c.prenom = 'Samira');

-- Commande CMD-2025-014 - bni Lazaar Abdelkader
INSERT INTO commandes (id, numero, client_id, statut, date_commande, date_livraison, remise, frais_livraison, notes, cree_par, mode_paiement, statut_paiement)
SELECT '00000000-0000-0000-0000-00000000005e', 'CMD-2025-014', c.id, 'LIVREE', '2025-02-18 10:00:00', '2025-02-25 15:00:00', 100, 25, 'Commande générée automatiquement V22', u.id, 'VIREMENT', 'PAYE'
FROM clients c, users u
WHERE c.nom = 'bni Lazaar' AND c.prenom = 'Abdelkader' AND u.username = 'admin';

INSERT INTO lignes_commande (id, commande_id, produit_id, nom_produit_snapshot, quantite, prix_unitaire, sous_total)
SELECT '00000000-0000-0000-0000-00000000005f', cmd.id, p.id, p.nom_fr, 4, 280.0, 1120.0
FROM commandes cmd, produits p
WHERE cmd.numero = 'CMD-2025-014' AND p.reference = 'PAN-DECOUV';

INSERT INTO lignes_commande (id, commande_id, produit_id, nom_produit_snapshot, quantite, prix_unitaire, sous_total)
SELECT '00000000-0000-0000-0000-000000000060', cmd.id, p.id, p.nom_fr, 5, 450.0, 2250.0
FROM commandes cmd, produits p
WHERE cmd.numero = 'CMD-2025-014' AND p.reference = 'ARG-ORG-500';

INSERT INTO lignes_commande (id, commande_id, produit_id, nom_produit_snapshot, quantite, prix_unitaire, sous_total)
SELECT '00000000-0000-0000-0000-000000000061', cmd.id, p.id, p.nom_fr, 1, 130.0, 130.0
FROM commandes cmd, produits p
WHERE cmd.numero = 'CMD-2025-014' AND p.reference = 'ARG-CAPIL';

UPDATE clients SET
    nombre_commandes = COALESCE(nombre_commandes, 0) + 1,
    dernier_achat = '2025-02-18 10:00:00',
    premier_achat = COALESCE(premier_achat, '2025-02-18 10:00:00')
WHERE id = (SELECT c.id FROM clients c, commandes cmd WHERE cmd.numero = 'CMD-2025-014' AND c.nom = 'bni Lazaar' AND c.prenom = 'Abdelkader');

-- -----------------------------------------------------------
-- 9. Mouvements de Stock (20 entries)
-- -----------------------------------------------------------

INSERT INTO mouvements_stock (id, produit_id, type, quantite, stock_avant, stock_apres, reference, notes)
SELECT '00000000-0000-0000-0000-000000000062', p.id, 'ENTREE', 7, p.stock_actuel, p.stock_actuel + 7, 'V22-SEED', 'Entrée de stock'
FROM produits p WHERE p.reference = 'HUILE-BIO-MINI';

INSERT INTO mouvements_stock (id, produit_id, type, quantite, stock_avant, stock_apres, reference, notes)
SELECT '00000000-0000-0000-0000-000000000063', p.id, 'ENTREE', 12, p.stock_actuel, p.stock_actuel + 12, 'V22-SEED', 'Entrée de stock'
FROM produits p WHERE p.reference = 'ARG-ORG-1L';

INSERT INTO mouvements_stock (id, produit_id, type, quantite, stock_avant, stock_apres, reference, notes)
SELECT '00000000-0000-0000-0000-000000000064', p.id, 'ENTREE', 15, p.stock_actuel, p.stock_actuel + 15, 'V22-SEED', 'Entrée de stock'
FROM produits p WHERE p.reference = 'GEL-DOUCHE';

INSERT INTO mouvements_stock (id, produit_id, type, quantite, stock_avant, stock_apres, reference, notes)
SELECT '00000000-0000-0000-0000-000000000065', p.id, 'ENTREE', 6, p.stock_actuel, p.stock_actuel + 6, 'V22-SEED', 'Entrée de stock'
FROM produits p WHERE p.reference = 'SAV-MIEL';

INSERT INTO mouvements_stock (id, produit_id, type, quantite, stock_avant, stock_apres, reference, notes)
SELECT '00000000-0000-0000-0000-000000000066', p.id, 'ENTREE', 1, p.stock_actuel, p.stock_actuel + 1, 'V22-SEED', 'Entrée de stock'
FROM produits p WHERE p.reference = 'SAV-MIEL';

INSERT INTO mouvements_stock (id, produit_id, type, quantite, stock_avant, stock_apres, reference, notes)
SELECT '00000000-0000-0000-0000-000000000067', p.id, 'SORTIE', 3, p.stock_actuel, p.stock_actuel + -3, 'V22-SEED', 'Ajustement de stock'
FROM produits p WHERE p.reference = 'ARG-CAPIL';

INSERT INTO mouvements_stock (id, produit_id, type, quantite, stock_avant, stock_apres, reference, notes)
SELECT '00000000-0000-0000-0000-000000000068', p.id, 'ENTREE', 2, p.stock_actuel, p.stock_actuel + 2, 'V22-SEED', 'Entrée de stock'
FROM produits p WHERE p.reference = 'ARG-ORG-500';

INSERT INTO mouvements_stock (id, produit_id, type, quantite, stock_avant, stock_apres, reference, notes)
SELECT '00000000-0000-0000-0000-000000000069', p.id, 'ENTREE', 4, p.stock_actuel, p.stock_actuel + 4, 'V22-SEED', 'Entrée de stock'
FROM produits p WHERE p.reference = 'PAN-DECOUV';

INSERT INTO mouvements_stock (id, produit_id, type, quantite, stock_avant, stock_apres, reference, notes)
SELECT '00000000-0000-0000-0000-00000000006a', p.id, 'ENTREE', 2, p.stock_actuel, p.stock_actuel + 2, 'V22-SEED', 'Entrée de stock'
FROM produits p WHERE p.reference = 'ARG-ORG-1L';

INSERT INTO mouvements_stock (id, produit_id, type, quantite, stock_avant, stock_apres, reference, notes)
SELECT '00000000-0000-0000-0000-00000000006b', p.id, 'SORTIE', 2, p.stock_actuel, p.stock_actuel + -2, 'V22-SEED', 'Ajustement de stock'
FROM produits p WHERE p.reference = 'ARG-COSM-SET';

INSERT INTO mouvements_stock (id, produit_id, type, quantite, stock_avant, stock_apres, reference, notes)
SELECT '00000000-0000-0000-0000-00000000006c', p.id, 'ENTREE', 3, p.stock_actuel, p.stock_actuel + 3, 'V22-SEED', 'Entrée de stock'
FROM produits p WHERE p.reference = 'TIS-ROMARIN';

INSERT INTO mouvements_stock (id, produit_id, type, quantite, stock_avant, stock_apres, reference, notes)
SELECT '00000000-0000-0000-0000-00000000006d', p.id, 'ENTREE', 15, p.stock_actuel, p.stock_actuel + 15, 'V22-SEED', 'Entrée de stock'
FROM produits p WHERE p.reference = 'TIS-MENTHE';

INSERT INTO mouvements_stock (id, produit_id, type, quantite, stock_avant, stock_apres, reference, notes)
SELECT '00000000-0000-0000-0000-00000000006e', p.id, 'ENTREE', 6, p.stock_actuel, p.stock_actuel + 6, 'V22-SEED', 'Entrée de stock'
FROM produits p WHERE p.reference = 'ARG-COSM-SET';

INSERT INTO mouvements_stock (id, produit_id, type, quantite, stock_avant, stock_apres, reference, notes)
SELECT '00000000-0000-0000-0000-00000000006f', p.id, 'ENTREE', 6, p.stock_actuel, p.stock_actuel + 6, 'V22-SEED', 'Entrée de stock'
FROM produits p WHERE p.reference = 'CR-MAIN';

INSERT INTO mouvements_stock (id, produit_id, type, quantite, stock_avant, stock_apres, reference, notes)
SELECT '00000000-0000-0000-0000-000000000070', p.id, 'ENTREE', 1, p.stock_actuel, p.stock_actuel + 1, 'V22-SEED', 'Entrée de stock'
FROM produits p WHERE p.reference = 'TIS-THYM';

INSERT INTO mouvements_stock (id, produit_id, type, quantite, stock_avant, stock_apres, reference, notes)
SELECT '00000000-0000-0000-0000-000000000071', p.id, 'ENTREE', 3, p.stock_actuel, p.stock_actuel + 3, 'V22-SEED', 'Entrée de stock'
FROM produits p WHERE p.reference = 'HUILE-CORPS';

INSERT INTO mouvements_stock (id, produit_id, type, quantite, stock_avant, stock_apres, reference, notes)
SELECT '00000000-0000-0000-0000-000000000072', p.id, 'ENTREE', 15, p.stock_actuel, p.stock_actuel + 15, 'V22-SEED', 'Entrée de stock'
FROM produits p WHERE p.reference = 'ARG-CAPIL';

INSERT INTO mouvements_stock (id, produit_id, type, quantite, stock_avant, stock_apres, reference, notes)
SELECT '00000000-0000-0000-0000-000000000073', p.id, 'ENTREE', 14, p.stock_actuel, p.stock_actuel + 14, 'V22-SEED', 'Entrée de stock'
FROM produits p WHERE p.reference = 'ARG-ORG-1L';

INSERT INTO mouvements_stock (id, produit_id, type, quantite, stock_avant, stock_apres, reference, notes)
SELECT '00000000-0000-0000-0000-000000000074', p.id, 'ENTREE', 5, p.stock_actuel, p.stock_actuel + 5, 'V22-SEED', 'Entrée de stock'
FROM produits p WHERE p.reference = 'HUILE-CORPS';

INSERT INTO mouvements_stock (id, produit_id, type, quantite, stock_avant, stock_apres, reference, notes)
SELECT '00000000-0000-0000-0000-000000000075', p.id, 'ENTREE', 2, p.stock_actuel, p.stock_actuel + 2, 'V22-SEED', 'Entrée de stock'
FROM produits p WHERE p.reference = 'SAV-LAVANDE';

-- -----------------------------------------------------------
-- 10. Achats Matières (8 entries)
-- -----------------------------------------------------------

INSERT INTO achats_matieres (id, matiere_id, fournisseur_id, quantite, prix_unitaire, montant_total, date_achat, notes)
SELECT '00000000-0000-0000-0000-000000000076', m.id, f.id, 61, 52.36, 3193.96, '2025-03-21', 'Achat seed V22'
FROM matieres_premieres m, fournisseurs f
WHERE m.nom_fr = 'Noix d''Argan Grillees' AND f.nom = 'Sachets & Emballages' ;

INSERT INTO achats_matieres (id, matiere_id, fournisseur_id, quantite, prix_unitaire, montant_total, date_achat, notes)
SELECT '00000000-0000-0000-0000-000000000077', m.id, f.id, 76, 67.92, 5161.92, '2025-01-08', 'Achat seed V22'
FROM matieres_premieres m, fournisseurs f
WHERE m.nom_fr = 'Pulpe d''Argan' AND f.nom = 'Cooperative Taroudant' ;

INSERT INTO achats_matieres (id, matiere_id, fournisseur_id, quantite, prix_unitaire, montant_total, date_achat, notes)
SELECT '00000000-0000-0000-0000-000000000078', m.id, f.id, 100, 48.08, 4808.0, '2025-01-07', 'Achat seed V22'
FROM matieres_premieres m, fournisseurs f
WHERE m.nom_fr = 'Feuilles de Romarin' AND f.nom = 'Fournisseur General' ;

INSERT INTO achats_matieres (id, matiere_id, fournisseur_id, quantite, prix_unitaire, montant_total, date_achat, notes)
SELECT '00000000-0000-0000-0000-000000000079', m.id, f.id, 100, 34.88, 3488.0, '2025-04-13', 'Achat seed V22'
FROM matieres_premieres m, fournisseurs f
WHERE m.nom_fr = 'Fleurs de Lavande' AND f.nom = 'Verre Industriel' ;

INSERT INTO achats_matieres (id, matiere_id, fournisseur_id, quantite, prix_unitaire, montant_total, date_achat, notes)
SELECT '00000000-0000-0000-0000-00000000007a', m.id, f.id, 56, 38.54, 2158.24, '2025-02-24', 'Achat seed V22'
FROM matieres_premieres m, fournisseurs f
WHERE m.nom_fr = 'Feuilles de Menthe' AND f.nom = 'Sachets & Emballages' ;

INSERT INTO achats_matieres (id, matiere_id, fournisseur_id, quantite, prix_unitaire, montant_total, date_achat, notes)
SELECT '00000000-0000-0000-0000-00000000007b', m.id, f.id, 157, 38.39, 6027.23, '2025-05-14', 'Achat seed V22'
FROM matieres_premieres m, fournisseurs f
WHERE m.nom_fr = 'Amandes de Noix' AND f.nom = 'Fournisseur General' ;

INSERT INTO achats_matieres (id, matiere_id, fournisseur_id, quantite, prix_unitaire, montant_total, date_achat, notes)
SELECT '00000000-0000-0000-0000-00000000007c', m.id, f.id, 122, 45.34, 5531.48, '2025-02-17', 'Achat seed V22'
FROM matieres_premieres m, fournisseurs f
WHERE m.nom_fr = 'Huile de Support (Jojoba)' AND f.nom = 'Verre Industriel' ;

INSERT INTO achats_matieres (id, matiere_id, fournisseur_id, quantite, prix_unitaire, montant_total, date_achat, notes)
SELECT '00000000-0000-0000-0000-00000000007d', m.id, f.id, 43, 72.9, 3134.7, '2025-01-05', 'Achat seed V22'
FROM matieres_premieres m, fournisseurs f
WHERE m.nom_fr = 'Cire d''Abeille' AND f.nom = 'Agri-Bio Souss' ;

-- -----------------------------------------------------------
-- 11. Achats Emballages (8 entries)
-- -----------------------------------------------------------

INSERT INTO achats_emballages (id, emballage_id, fournisseur_id, quantite, prix_unitaire, montant_total, date_achat, notes)
SELECT '00000000-0000-0000-0000-00000000007e', e.id, f.id, 455, 14.25, 6483.75, '2025-05-03', 'Achat seed V22'
FROM emballages e, fournisseurs f
WHERE e.nom_fr = 'Flacon Pompette 100ml' AND f.nom = 'Verre Industriel' ;

INSERT INTO achats_emballages (id, emballage_id, fournisseur_id, quantite, prix_unitaire, montant_total, date_achat, notes)
SELECT '00000000-0000-0000-0000-00000000007f', e.id, f.id, 245, 12.73, 3118.85, '2025-04-17', 'Achat seed V22'
FROM emballages e, fournisseurs f
WHERE e.nom_fr = 'Pot Verre 200ml' AND f.nom = 'Cooperative Argan Tiznit' ;

INSERT INTO achats_emballages (id, emballage_id, fournisseur_id, quantite, prix_unitaire, montant_total, date_achat, notes)
SELECT '00000000-0000-0000-0000-000000000080', e.id, f.id, 333, 17.49, 5824.17, '2025-01-22', 'Achat seed V22'
FROM emballages e, fournisseurs f
WHERE e.nom_fr = 'Boite Carton Petite' AND f.nom = 'Fournisseur General' ;

INSERT INTO achats_emballages (id, emballage_id, fournisseur_id, quantite, prix_unitaire, montant_total, date_achat, notes)
SELECT '00000000-0000-0000-0000-000000000081', e.id, f.id, 108, 14.27, 1541.16, '2025-05-25', 'Achat seed V22'
FROM emballages e, fournisseurs f
WHERE e.nom_fr = 'Boite Carton Grande' AND f.nom = 'Cooperative Argan Tiznit' ;

INSERT INTO achats_emballages (id, emballage_id, fournisseur_id, quantite, prix_unitaire, montant_total, date_achat, notes)
SELECT '00000000-0000-0000-0000-000000000082', e.id, f.id, 443, 13.54, 5998.22, '2025-01-10', 'Achat seed V22'
FROM emballages e, fournisseurs f
WHERE e.nom_fr = 'Sachet Kraft Simple' AND f.nom = 'Verre Industriel' ;

INSERT INTO achats_emballages (id, emballage_id, fournisseur_id, quantite, prix_unitaire, montant_total, date_achat, notes)
SELECT '00000000-0000-0000-0000-000000000083', e.id, f.id, 130, 10.17, 1322.1, '2025-03-17', 'Achat seed V22'
FROM emballages e, fournisseurs f
WHERE e.nom_fr = 'Bouteille Verre 500ml' AND f.nom = 'Fourniture Agricole' ;

INSERT INTO achats_emballages (id, emballage_id, fournisseur_id, quantite, prix_unitaire, montant_total, date_achat, notes)
SELECT '00000000-0000-0000-0000-000000000084', e.id, f.id, 309, 18.43, 5694.87, '2025-03-21', 'Achat seed V22'
FROM emballages e, fournisseurs f
WHERE e.nom_fr = 'Ruban & Etiquette' AND f.nom = 'Sachets & Emballages' ;

INSERT INTO achats_emballages (id, emballage_id, fournisseur_id, quantite, prix_unitaire, montant_total, date_achat, notes)
SELECT '00000000-0000-0000-0000-000000000085', e.id, f.id, 361, 5.58, 2014.38, '2025-03-25', 'Achat seed V22'
FROM emballages e, fournisseurs f
WHERE e.nom_fr = 'Film Retractable' AND f.nom = 'Fourniture Agricole' ;

-- -----------------------------------------------------------
-- 12. Presences (30 entries)
-- -----------------------------------------------------------

INSERT INTO presences (id, travailleur_id, date, present, taux_applique)
SELECT '00000000-0000-0000-0000-000000000086', t.id, '2025-05-01', TRUE, 125.0
FROM travailleurs t WHERE t.nom = 'Zaim' AND t.prenom = 'Youssef' ;

INSERT INTO presences (id, travailleur_id, date, present, taux_applique)
SELECT '00000000-0000-0000-0000-000000000087', t.id, '2025-01-04', TRUE, 105.0
FROM travailleurs t WHERE t.nom = 'Ghazali' AND t.prenom = 'Nadia' ;

INSERT INTO presences (id, travailleur_id, date, present, taux_applique)
SELECT '00000000-0000-0000-0000-000000000088', t.id, '2025-02-02', TRUE, 95.0
FROM travailleurs t WHERE t.nom = 'Touimi' AND t.prenom = 'Khadija' ;

INSERT INTO presences (id, travailleur_id, date, present, taux_applique)
SELECT '00000000-0000-0000-0000-000000000089', t.id, '2025-01-03', FALSE, 95.0
FROM travailleurs t WHERE t.nom = 'Kabbaj' AND t.prenom = 'Leila' ;

INSERT INTO presences (id, travailleur_id, date, present, taux_applique)
SELECT '00000000-0000-0000-0000-00000000008a', t.id, '2025-05-25', TRUE, 140.0
FROM travailleurs t WHERE t.nom = 'El Houari' AND t.prenom = 'Said' ;

INSERT INTO presences (id, travailleur_id, date, present, taux_applique)
SELECT '00000000-0000-0000-0000-00000000008b', t.id, '2025-04-18', TRUE, 100.0
FROM travailleurs t WHERE t.nom = 'Boujettou' AND t.prenom = 'Fatima' ;

INSERT INTO presences (id, travailleur_id, date, present, taux_applique)
SELECT '00000000-0000-0000-0000-00000000008c', t.id, '2025-05-20', FALSE, 95.0
FROM travailleurs t WHERE t.nom = 'Touimi' AND t.prenom = 'Khadija' ;

INSERT INTO presences (id, travailleur_id, date, present, taux_applique)
SELECT '00000000-0000-0000-0000-00000000008d', t.id, '2025-05-25', TRUE, 120.0
FROM travailleurs t WHERE t.nom = 'Alami' AND t.prenom = 'Hassan' ;

INSERT INTO presences (id, travailleur_id, date, present, taux_applique)
SELECT '00000000-0000-0000-0000-00000000008e', t.id, '2025-04-22', TRUE, 95.0
FROM travailleurs t WHERE t.nom = 'Touimi' AND t.prenom = 'Khadija' ;

INSERT INTO presences (id, travailleur_id, date, present, taux_applique)
SELECT '00000000-0000-0000-0000-00000000008f', t.id, '2025-05-15', TRUE, 105.0
FROM travailleurs t WHERE t.nom = 'Ghazali' AND t.prenom = 'Nadia' ;

INSERT INTO presences (id, travailleur_id, date, present, taux_applique)
SELECT '00000000-0000-0000-0000-000000000090', t.id, '2025-02-03', TRUE, 120.0
FROM travailleurs t WHERE t.nom = 'Alami' AND t.prenom = 'Hassan' ;

INSERT INTO presences (id, travailleur_id, date, present, taux_applique)
SELECT '00000000-0000-0000-0000-000000000091', t.id, '2025-05-18', TRUE, 110.0
FROM travailleurs t WHERE t.nom = 'Ait Baamrane' AND t.prenom = 'Mina' ;

INSERT INTO presences (id, travailleur_id, date, present, taux_applique)
SELECT '00000000-0000-0000-0000-000000000092', t.id, '2025-02-01', TRUE, 95.0
FROM travailleurs t WHERE t.nom = 'Kabbaj' AND t.prenom = 'Leila' ;

INSERT INTO presences (id, travailleur_id, date, present, taux_applique)
SELECT '00000000-0000-0000-0000-000000000093', t.id, '2025-02-03', TRUE, 110.0
FROM travailleurs t WHERE t.nom = 'Ait Baamrane' AND t.prenom = 'Mina' ;

INSERT INTO presences (id, travailleur_id, date, present, taux_applique)
SELECT '00000000-0000-0000-0000-000000000094', t.id, '2025-01-17', TRUE, 130.0
FROM travailleurs t WHERE t.nom = 'Sbihi' AND t.prenom = 'Mariam' ;

INSERT INTO presences (id, travailleur_id, date, present, taux_applique)
SELECT '00000000-0000-0000-0000-000000000095', t.id, '2025-04-07', TRUE, 95.0
FROM travailleurs t WHERE t.nom = 'Touimi' AND t.prenom = 'Khadija' ;

INSERT INTO presences (id, travailleur_id, date, present, taux_applique)
SELECT '00000000-0000-0000-0000-000000000096', t.id, '2025-05-16', TRUE, 95.0
FROM travailleurs t WHERE t.nom = 'Kabbaj' AND t.prenom = 'Leila' ;

INSERT INTO presences (id, travailleur_id, date, present, taux_applique)
SELECT '00000000-0000-0000-0000-000000000097', t.id, '2025-04-07', TRUE, 105.0
FROM travailleurs t WHERE t.nom = 'Ghazali' AND t.prenom = 'Nadia' ;

INSERT INTO presences (id, travailleur_id, date, present, taux_applique)
SELECT '00000000-0000-0000-0000-000000000098', t.id, '2025-04-12', FALSE, 140.0
FROM travailleurs t WHERE t.nom = 'El Houari' AND t.prenom = 'Said' ;

INSERT INTO presences (id, travailleur_id, date, present, taux_applique)
SELECT '00000000-0000-0000-0000-000000000099', t.id, '2025-04-24', TRUE, 115.0
FROM travailleurs t WHERE t.nom = 'Raji' AND t.prenom = 'Ahmed' ;

INSERT INTO presences (id, travailleur_id, date, present, taux_applique)
SELECT '00000000-0000-0000-0000-00000000009a', t.id, '2025-01-13', TRUE, 140.0
FROM travailleurs t WHERE t.nom = 'El Houari' AND t.prenom = 'Said' ;

INSERT INTO presences (id, travailleur_id, date, present, taux_applique)
SELECT '00000000-0000-0000-0000-00000000009b', t.id, '2025-02-07', TRUE, 140.0
FROM travailleurs t WHERE t.nom = 'El Houari' AND t.prenom = 'Said' ;

INSERT INTO presences (id, travailleur_id, date, present, taux_applique)
SELECT '00000000-0000-0000-0000-00000000009c', t.id, '2025-04-05', FALSE, 125.0
FROM travailleurs t WHERE t.nom = 'Zaim' AND t.prenom = 'Youssef' ;

INSERT INTO presences (id, travailleur_id, date, present, taux_applique)
SELECT '00000000-0000-0000-0000-00000000009d', t.id, '2025-03-15', TRUE, 100.0
FROM travailleurs t WHERE t.nom = 'Boujettou' AND t.prenom = 'Fatima' ;

INSERT INTO presences (id, travailleur_id, date, present, taux_applique)
SELECT '00000000-0000-0000-0000-00000000009e', t.id, '2025-04-18', TRUE, 140.0
FROM travailleurs t WHERE t.nom = 'El Houari' AND t.prenom = 'Said' ;

INSERT INTO presences (id, travailleur_id, date, present, taux_applique)
SELECT '00000000-0000-0000-0000-00000000009f', t.id, '2025-05-01', TRUE, 110.0
FROM travailleurs t WHERE t.nom = 'Ait Baamrane' AND t.prenom = 'Mina' ;

INSERT INTO presences (id, travailleur_id, date, present, taux_applique)
SELECT '00000000-0000-0000-0000-0000000000a0', t.id, '2025-02-14', FALSE, 120.0
FROM travailleurs t WHERE t.nom = 'Alami' AND t.prenom = 'Hassan' ;

INSERT INTO presences (id, travailleur_id, date, present, taux_applique)
SELECT '00000000-0000-0000-0000-0000000000a1', t.id, '2025-02-13', TRUE, 105.0
FROM travailleurs t WHERE t.nom = 'Ghazali' AND t.prenom = 'Nadia' ;

INSERT INTO presences (id, travailleur_id, date, present, taux_applique)
SELECT '00000000-0000-0000-0000-0000000000a2', t.id, '2025-04-01', FALSE, 100.0
FROM travailleurs t WHERE t.nom = 'Boujettou' AND t.prenom = 'Fatima' ;

INSERT INTO presences (id, travailleur_id, date, present, taux_applique)
SELECT '00000000-0000-0000-0000-0000000000a3', t.id, '2025-04-10', FALSE, 95.0
FROM travailleurs t WHERE t.nom = 'Touimi' AND t.prenom = 'Khadija' ;

-- -----------------------------------------------------------
-- 13. Paiements Travailleurs (10 entries)
-- -----------------------------------------------------------

INSERT INTO paiements_travailleurs (id, travailleur_id, montant, date_paiement, periode_debut, periode_fin)
SELECT '00000000-0000-0000-0000-0000000000a4', t.id, 3125.00, '2025-04-05', '2025-04-01', '2025-04-28'
FROM travailleurs t WHERE t.nom = 'Zaim' AND t.prenom = 'Youssef' ;

INSERT INTO paiements_travailleurs (id, travailleur_id, montant, date_paiement, periode_debut, periode_fin)
SELECT '00000000-0000-0000-0000-0000000000a5', t.id, 2640.00, '2025-02-02', '2025-02-01', '2025-02-28'
FROM travailleurs t WHERE t.nom = 'Alami' AND t.prenom = 'Hassan' ;

INSERT INTO paiements_travailleurs (id, travailleur_id, montant, date_paiement, periode_debut, periode_fin)
SELECT '00000000-0000-0000-0000-0000000000a6', t.id, 2375.00, '2025-05-02', '2025-05-01', '2025-05-28'
FROM travailleurs t WHERE t.nom = 'Kabbaj' AND t.prenom = 'Leila' ;

INSERT INTO paiements_travailleurs (id, travailleur_id, montant, date_paiement, periode_debut, periode_fin)
SELECT '00000000-0000-0000-0000-0000000000a7', t.id, 2600.00, '2025-01-19', '2025-01-01', '2025-01-28'
FROM travailleurs t WHERE t.nom = 'Sbihi' AND t.prenom = 'Mariam' ;

INSERT INTO paiements_travailleurs (id, travailleur_id, montant, date_paiement, periode_debut, periode_fin)
SELECT '00000000-0000-0000-0000-0000000000a8', t.id, 2520.00, '2025-05-06', '2025-05-01', '2025-05-28'
FROM travailleurs t WHERE t.nom = 'Ghazali' AND t.prenom = 'Nadia' ;

INSERT INTO paiements_travailleurs (id, travailleur_id, montant, date_paiement, periode_debut, periode_fin)
SELECT '00000000-0000-0000-0000-0000000000a9', t.id, 2640.00, '2025-01-28', '2025-01-01', '2025-01-28'
FROM travailleurs t WHERE t.nom = 'Ait Baamrane' AND t.prenom = 'Mina' ;

INSERT INTO paiements_travailleurs (id, travailleur_id, montant, date_paiement, periode_debut, periode_fin)
SELECT '00000000-0000-0000-0000-0000000000aa', t.id, 2000.00, '2025-05-03', '2025-05-01', '2025-05-28'
FROM travailleurs t WHERE t.nom = 'Boujettou' AND t.prenom = 'Fatima' ;

INSERT INTO paiements_travailleurs (id, travailleur_id, montant, date_paiement, periode_debut, periode_fin)
SELECT '00000000-0000-0000-0000-0000000000ab', t.id, 2760.00, '2025-01-19', '2025-01-01', '2025-01-28'
FROM travailleurs t WHERE t.nom = 'Alami' AND t.prenom = 'Hassan' ;

INSERT INTO paiements_travailleurs (id, travailleur_id, montant, date_paiement, periode_debut, periode_fin)
SELECT '00000000-0000-0000-0000-0000000000ac', t.id, 2880.00, '2025-05-02', '2025-05-01', '2025-05-28'
FROM travailleurs t WHERE t.nom = 'Alami' AND t.prenom = 'Hassan' ;

INSERT INTO paiements_travailleurs (id, travailleur_id, montant, date_paiement, periode_debut, periode_fin)
SELECT '00000000-0000-0000-0000-0000000000ad', t.id, 1900.00, '2025-04-22', '2025-04-01', '2025-04-28'
FROM travailleurs t WHERE t.nom = 'Kabbaj' AND t.prenom = 'Leila' ;

-- -----------------------------------------------------------
-- 14. Fiches Paie (12 entries)
-- -----------------------------------------------------------

INSERT INTO fiches_paie (id, employe_id, mois, annee, salaire_base, primes, deductions, salaire_net, date_generation, pdf_generer)
SELECT '00000000-0000-0000-0000-0000000000ae', emp.id, 1, 2025, 15000.00, 1625.51, 770.5, 15855.01, '2025-01-01 08:00:00', FALSE
FROM employes emp WHERE emp.nom = 'El Idrissi' AND emp.prenom = 'Karim' ;

INSERT INTO fiches_paie (id, employe_id, mois, annee, salaire_base, primes, deductions, salaire_net, date_generation, pdf_generer)
SELECT '00000000-0000-0000-0000-0000000000af', emp.id, 2, 2025, 15000.00, 2152.06, 483.83, 16668.23, '2025-02-01 08:00:00', FALSE
FROM employes emp WHERE emp.nom = 'El Idrissi' AND emp.prenom = 'Karim' ;

INSERT INTO fiches_paie (id, employe_id, mois, annee, salaire_base, primes, deductions, salaire_net, date_generation, pdf_generer)
SELECT '00000000-0000-0000-0000-0000000000b0', emp.id, 1, 2025, 9000.00, 1094.57, 308.89, 9785.68, '2025-01-01 08:00:00', FALSE
FROM employes emp WHERE emp.nom = 'Benchekroun' AND emp.prenom = 'Samir' ;

INSERT INTO fiches_paie (id, employe_id, mois, annee, salaire_base, primes, deductions, salaire_net, date_generation, pdf_generer)
SELECT '00000000-0000-0000-0000-0000000000b1', emp.id, 2, 2025, 9000.00, 806.21, 542.71, 9263.5, '2025-02-01 08:00:00', FALSE
FROM employes emp WHERE emp.nom = 'Benchekroun' AND emp.prenom = 'Samir' ;

INSERT INTO fiches_paie (id, employe_id, mois, annee, salaire_base, primes, deductions, salaire_net, date_generation, pdf_generer)
SELECT '00000000-0000-0000-0000-0000000000b2', emp.id, 1, 2025, 7500.00, 600.0, 292.28, 7807.72, '2025-01-01 08:00:00', FALSE
FROM employes emp WHERE emp.nom = 'El Ouafi' AND emp.prenom = 'Najat' ;

INSERT INTO fiches_paie (id, employe_id, mois, annee, salaire_base, primes, deductions, salaire_net, date_generation, pdf_generer)
SELECT '00000000-0000-0000-0000-0000000000b3', emp.id, 2, 2025, 7500.00, 938.9, 182.64, 8256.26, '2025-02-01 08:00:00', FALSE
FROM employes emp WHERE emp.nom = 'El Ouafi' AND emp.prenom = 'Najat' ;

INSERT INTO fiches_paie (id, employe_id, mois, annee, salaire_base, primes, deductions, salaire_net, date_generation, pdf_generer)
SELECT '00000000-0000-0000-0000-0000000000b4', emp.id, 1, 2025, 8000.00, 766.63, 639.26, 8127.37, '2025-01-01 08:00:00', FALSE
FROM employes emp WHERE emp.nom = 'Hamidi' AND emp.prenom = 'Reda' ;

INSERT INTO fiches_paie (id, employe_id, mois, annee, salaire_base, primes, deductions, salaire_net, date_generation, pdf_generer)
SELECT '00000000-0000-0000-0000-0000000000b5', emp.id, 2, 2025, 8000.00, 1196.88, 195.17, 9001.71, '2025-02-01 08:00:00', FALSE
FROM employes emp WHERE emp.nom = 'Hamidi' AND emp.prenom = 'Reda' ;

INSERT INTO fiches_paie (id, employe_id, mois, annee, salaire_base, primes, deductions, salaire_net, date_generation, pdf_generer)
SELECT '00000000-0000-0000-0000-0000000000b6', emp.id, 1, 2025, 7000.00, 499.21, 251.38, 7247.83, '2025-01-01 08:00:00', FALSE
FROM employes emp WHERE emp.nom = 'Bennani' AND emp.prenom = 'Salma' ;

INSERT INTO fiches_paie (id, employe_id, mois, annee, salaire_base, primes, deductions, salaire_net, date_generation, pdf_generer)
SELECT '00000000-0000-0000-0000-0000000000b7', emp.id, 2, 2025, 7000.00, 1003.28, 509.96, 7493.32, '2025-02-01 08:00:00', FALSE
FROM employes emp WHERE emp.nom = 'Bennani' AND emp.prenom = 'Salma' ;

INSERT INTO fiches_paie (id, employe_id, mois, annee, salaire_base, primes, deductions, salaire_net, date_generation, pdf_generer)
SELECT '00000000-0000-0000-0000-0000000000b8', emp.id, 1, 2025, 6500.00, 896.53, 274.12, 7122.41, '2025-01-01 08:00:00', FALSE
FROM employes emp WHERE emp.nom = 'Lahlou' AND emp.prenom = 'Kamal' ;

INSERT INTO fiches_paie (id, employe_id, mois, annee, salaire_base, primes, deductions, salaire_net, date_generation, pdf_generer)
SELECT '00000000-0000-0000-0000-0000000000b9', emp.id, 2, 2025, 6500.00, 427.54, 455.16, 6472.38, '2025-02-01 08:00:00', FALSE
FROM employes emp WHERE emp.nom = 'Lahlou' AND emp.prenom = 'Kamal' ;

-- -----------------------------------------------------------
-- 15. Inventaires (2 with lines)
-- -----------------------------------------------------------

-- Inventaire 1: Fin 2024
INSERT INTO inventaires (id, date_debut, date_fin, statut, notes, cree_par)
SELECT '00000000-0000-0000-0000-0000000000ba', '2024-12-20 08:00:00', '2024-12-22 18:00:00', 'VALIDE', 'Inventaire fin d''année 2024', u.id
FROM users u WHERE u.username = 'admin' ;

INSERT INTO lignes_inventaire (id, inventaire_id, produit_id, stock_theorique, stock_physique, notes)
SELECT '00000000-0000-0000-0000-0000000000bb', inv.id, p.id, 95, 96, 'OK'
FROM inventaires inv, produits p
WHERE inv.statut = 'VALIDE' AND p.reference = 'ARG-ORG-500'
;

INSERT INTO lignes_inventaire (id, inventaire_id, produit_id, stock_theorique, stock_physique, notes)
SELECT '00000000-0000-0000-0000-0000000000bc', inv.id, p.id, 83, 88, 'Écart constaté'
FROM inventaires inv, produits p
WHERE inv.statut = 'VALIDE' AND p.reference = 'ARG-ORG-1L'
;

INSERT INTO lignes_inventaire (id, inventaire_id, produit_id, stock_theorique, stock_physique, notes)
SELECT '00000000-0000-0000-0000-0000000000bd', inv.id, p.id, 6, 11, 'Écart constaté'
FROM inventaires inv, produits p
WHERE inv.statut = 'VALIDE' AND p.reference = 'CR-MAIN'
;

INSERT INTO lignes_inventaire (id, inventaire_id, produit_id, stock_theorique, stock_physique, notes)
SELECT '00000000-0000-0000-0000-0000000000be', inv.id, p.id, 43, 41, 'Écart constaté'
FROM inventaires inv, produits p
WHERE inv.statut = 'VALIDE' AND p.reference = 'SH-ARGAN'
;

INSERT INTO lignes_inventaire (id, inventaire_id, produit_id, stock_theorique, stock_physique, notes)
SELECT '00000000-0000-0000-0000-0000000000bf', inv.id, p.id, 22, 23, 'OK'
FROM inventaires inv, produits p
WHERE inv.statut = 'VALIDE' AND p.reference = 'GEL-DOUCHE'
;

INSERT INTO lignes_inventaire (id, inventaire_id, produit_id, stock_theorique, stock_physique, notes)
SELECT '00000000-0000-0000-0000-0000000000c0', inv.id, p.id, 19, 17, 'Écart constaté'
FROM inventaires inv, produits p
WHERE inv.statut = 'VALIDE' AND p.reference = 'TIS-THYM'
;

INSERT INTO lignes_inventaire (id, inventaire_id, produit_id, stock_theorique, stock_physique, notes)
SELECT '00000000-0000-0000-0000-0000000000c1', inv.id, p.id, 100, 105, 'Écart constaté'
FROM inventaires inv, produits p
WHERE inv.statut = 'VALIDE' AND p.reference = 'TIS-ROMARIN'
;

INSERT INTO lignes_inventaire (id, inventaire_id, produit_id, stock_theorique, stock_physique, notes)
SELECT '00000000-0000-0000-0000-0000000000c2', inv.id, p.id, 24, 25, 'OK'
FROM inventaires inv, produits p
WHERE inv.statut = 'VALIDE' AND p.reference = 'TIS-MENTHE'
;

INSERT INTO lignes_inventaire (id, inventaire_id, produit_id, stock_theorique, stock_physique, notes)
SELECT '00000000-0000-0000-0000-0000000000c3', inv.id, p.id, 41, 41, 'OK'
FROM inventaires inv, produits p
WHERE inv.statut = 'VALIDE' AND p.reference = 'SAV-LAVANDE'
;

INSERT INTO lignes_inventaire (id, inventaire_id, produit_id, stock_theorique, stock_physique, notes)
SELECT '00000000-0000-0000-0000-0000000000c4', inv.id, p.id, 96, 98, 'Écart constaté'
FROM inventaires inv, produits p
WHERE inv.statut = 'VALIDE' AND p.reference = 'SAV-MIEL'
;

-- Inventaire 2: Mi-2025 (en cours)
INSERT INTO inventaires (id, date_debut, date_fin, statut, notes, cree_par)
SELECT '00000000-0000-0000-0000-0000000000c5', '2025-06-15 08:00:00', NULL, 'EN_COURS', 'Inventaire semestriel juin 2025', u.id
FROM users u WHERE u.username = 'admin' ;

INSERT INTO lignes_inventaire (id, inventaire_id, produit_id, stock_theorique, stock_physique)
SELECT '00000000-0000-0000-0000-0000000000c6', inv.id, p.id, 31, 31
FROM inventaires inv, produits p
WHERE inv.statut = 'EN_COURS' AND p.reference = 'ARG-ORG-500'
;

INSERT INTO lignes_inventaire (id, inventaire_id, produit_id, stock_theorique, stock_physique)
SELECT '00000000-0000-0000-0000-0000000000c7', inv.id, p.id, 69, 70
FROM inventaires inv, produits p
WHERE inv.statut = 'EN_COURS' AND p.reference = 'ARG-ORG-1L'
;

INSERT INTO lignes_inventaire (id, inventaire_id, produit_id, stock_theorique, stock_physique)
SELECT '00000000-0000-0000-0000-0000000000c8', inv.id, p.id, 37, 35
FROM inventaires inv, produits p
WHERE inv.statut = 'EN_COURS' AND p.reference = 'CR-MAIN'
;

INSERT INTO lignes_inventaire (id, inventaire_id, produit_id, stock_theorique, stock_physique)
SELECT '00000000-0000-0000-0000-0000000000c9', inv.id, p.id, 16, 17
FROM inventaires inv, produits p
WHERE inv.statut = 'EN_COURS' AND p.reference = 'SH-ARGAN'
;

INSERT INTO lignes_inventaire (id, inventaire_id, produit_id, stock_theorique, stock_physique)
SELECT '00000000-0000-0000-0000-0000000000ca', inv.id, p.id, 40, 38
FROM inventaires inv, produits p
WHERE inv.statut = 'EN_COURS' AND p.reference = 'GEL-DOUCHE'
;

-- -----------------------------------------------------------
-- 16. Audit Logs (15 entries)
-- -----------------------------------------------------------

INSERT INTO audit_logs (id, user_id, action, entity_type, entity_id, old_value_json, new_value_json, details, timestamp)
SELECT '00000000-0000-0000-0000-0000000000cb', CAST(u.id AS VARCHAR), 'CREATE', 'PRODUIT', 'seed-v22', NULL, '{"seed":"V22"}', 'Création du produit', '2025-01-11 10:40:00'
FROM users u WHERE u.username = 'admin' ;

INSERT INTO audit_logs (id, user_id, action, entity_type, entity_id, old_value_json, new_value_json, details, timestamp)
SELECT '00000000-0000-0000-0000-0000000000cc', CAST(u.id AS VARCHAR), 'UPDATE', 'PRODUIT', 'seed-v22', NULL, '{"seed":"V22"}', 'Mise à jour du produit', '2025-03-06 15:35:00'
FROM users u WHERE u.username = 'admin' ;

INSERT INTO audit_logs (id, user_id, action, entity_type, entity_id, old_value_json, new_value_json, details, timestamp)
SELECT '00000000-0000-0000-0000-0000000000cd', CAST(u.id AS VARCHAR), 'CREATE', 'CLIENT', 'seed-v22', NULL, '{"seed":"V22"}', 'Création du client', '2025-04-18 08:07:00'
FROM users u WHERE u.username = 'admin' ;

INSERT INTO audit_logs (id, user_id, action, entity_type, entity_id, old_value_json, new_value_json, details, timestamp)
SELECT '00000000-0000-0000-0000-0000000000ce', CAST(u.id AS VARCHAR), 'UPDATE', 'CLIENT', 'seed-v22', NULL, '{"seed":"V22"}', 'Mise à jour du client', '2025-01-23 10:34:00'
FROM users u WHERE u.username = 'admin' ;

INSERT INTO audit_logs (id, user_id, action, entity_type, entity_id, old_value_json, new_value_json, details, timestamp)
SELECT '00000000-0000-0000-0000-0000000000cf', CAST(u.id AS VARCHAR), 'CREATE', 'FOURNISSEUR', 'seed-v22', NULL, '{"seed":"V22"}', 'Création du fournisseur', '2025-01-12 17:35:00'
FROM users u WHERE u.username = 'admin' ;

INSERT INTO audit_logs (id, user_id, action, entity_type, entity_id, old_value_json, new_value_json, details, timestamp)
SELECT '00000000-0000-0000-0000-0000000000d0', CAST(u.id AS VARCHAR), 'UPDATE_STATUS', 'COMMANDE', 'seed-v22', NULL, '{"seed":"V22"}', 'Changement de statut commande', '2025-02-14 10:02:00'
FROM users u WHERE u.username = 'admin' ;

INSERT INTO audit_logs (id, user_id, action, entity_type, entity_id, old_value_json, new_value_json, details, timestamp)
SELECT '00000000-0000-0000-0000-0000000000d1', CAST(u.id AS VARCHAR), 'CREATE', 'COMMANDE', 'seed-v22', NULL, '{"seed":"V22"}', 'Nouvelle commande', '2025-03-12 08:57:00'
FROM users u WHERE u.username = 'admin' ;

INSERT INTO audit_logs (id, user_id, action, entity_type, entity_id, old_value_json, new_value_json, details, timestamp)
SELECT '00000000-0000-0000-0000-0000000000d2', CAST(u.id AS VARCHAR), 'UPDATE', 'TRAVAILLEUR', 'seed-v22', NULL, '{"seed":"V22"}', 'Modification travailleur', '2025-03-07 11:42:00'
FROM users u WHERE u.username = 'admin' ;

INSERT INTO audit_logs (id, user_id, action, entity_type, entity_id, old_value_json, new_value_json, details, timestamp)
SELECT '00000000-0000-0000-0000-0000000000d3', CAST(u.id AS VARCHAR), 'CREATE', 'EMPLOYE', 'seed-v22', NULL, '{"seed":"V22"}', 'Création employé', '2025-01-12 16:56:00'
FROM users u WHERE u.username = 'admin' ;

INSERT INTO audit_logs (id, user_id, action, entity_type, entity_id, old_value_json, new_value_json, details, timestamp)
SELECT '00000000-0000-0000-0000-0000000000d4', CAST(u.id AS VARCHAR), 'UPDATE', 'EMPLOYE', 'seed-v22', NULL, '{"seed":"V22"}', 'Modification employé', '2025-04-20 10:59:00'
FROM users u WHERE u.username = 'admin' ;

INSERT INTO audit_logs (id, user_id, action, entity_type, entity_id, old_value_json, new_value_json, details, timestamp)
SELECT '00000000-0000-0000-0000-0000000000d5', CAST(u.id AS VARCHAR), 'CREATE', 'INVENTAIRE', 'seed-v22', NULL, '{"seed":"V22"}', 'Inventaire créé', '2025-02-06 10:56:00'
FROM users u WHERE u.username = 'admin' ;

INSERT INTO audit_logs (id, user_id, action, entity_type, entity_id, old_value_json, new_value_json, details, timestamp)
SELECT '00000000-0000-0000-0000-0000000000d6', CAST(u.id AS VARCHAR), 'UPDATE', 'FOURNISSEUR', 'seed-v22', NULL, '{"seed":"V22"}', 'Note fournisseur mise à jour', '2025-04-01 10:47:00'
FROM users u WHERE u.username = 'admin' ;

INSERT INTO audit_logs (id, user_id, action, entity_type, entity_id, old_value_json, new_value_json, details, timestamp)
SELECT '00000000-0000-0000-0000-0000000000d7', CAST(u.id AS VARCHAR), 'DELETE', 'PRODUIT', 'seed-v22', NULL, '{"seed":"V22"}', 'Produit désactivé', '2025-03-14 11:17:00'
FROM users u WHERE u.username = 'admin' ;

INSERT INTO audit_logs (id, user_id, action, entity_type, entity_id, old_value_json, new_value_json, details, timestamp)
SELECT '00000000-0000-0000-0000-0000000000d8', CAST(u.id AS VARCHAR), 'CREATE', 'NOTIFICATION', 'seed-v22', NULL, '{"seed":"V22"}', 'Notification envoyée', '2025-02-23 09:24:00'
FROM users u WHERE u.username = 'admin' ;

INSERT INTO audit_logs (id, user_id, action, entity_type, entity_id, old_value_json, new_value_json, details, timestamp)
SELECT '00000000-0000-0000-0000-0000000000d9', CAST(u.id AS VARCHAR), 'UPDATE', 'COMMANDE', 'seed-v22', NULL, '{"seed":"V22"}', 'Paiement confirmé', '2025-01-16 11:12:00'
FROM users u WHERE u.username = 'admin' ;

-- -----------------------------------------------------------
-- 17. Notifications (10 entries)
-- -----------------------------------------------------------

INSERT INTO notifications (id, type, titre, message, destinataire_id, lue, lien, created_at)
SELECT '00000000-0000-0000-0000-0000000000da', 'STOCK_BAS', 'Stock bas : Huile d''Argan Bio 50ml', 'Le stock est de 5 unités, seuil minimum 10. Veuillez commander.', u.id, TRUE, '/produits', '2025-04-12 12:52:00'
FROM users u WHERE u.username = 'admin' ;

INSERT INTO notifications (id, type, titre, message, destinataire_id, lue, lien, created_at)
SELECT '00000000-0000-0000-0000-0000000000db', 'STOCK_BAS', 'Stock bas : Sac Kraft Simple', 'Le stock est de 10 unités, seuil minimum 50.', u.id, TRUE, '/emballages', '2025-02-08 08:42:00'
FROM users u WHERE u.username = 'gestionnaire' ;

INSERT INTO notifications (id, type, titre, message, destinataire_id, lue, lien, created_at)
SELECT '00000000-0000-0000-0000-0000000000dc', 'STOCK_BAS', 'Stock bas : Amandes Douces', 'Le stock est de 8 kg, seuil minimum 20 kg.', u.id, TRUE, '/matieres', '2025-02-13 13:17:00'
FROM users u WHERE u.username = 'admin' ;

INSERT INTO notifications (id, type, titre, message, destinataire_id, lue, lien, created_at)
SELECT '00000000-0000-0000-0000-0000000000dd', 'NOUVELLE_COMMANDE', 'Nouvelle commande urgente', 'Commande de Rachid Mouline en attente de confirmation.', u.id, FALSE, '/commandes', '2025-01-25 12:22:00'
FROM users u WHERE u.username = 'gestionnaire' ;

INSERT INTO notifications (id, type, titre, message, destinataire_id, lue, lien, created_at)
SELECT '00000000-0000-0000-0000-0000000000de', 'NOUVELLE_COMMANDE', 'Commande export', 'Abdelkader bni Lazaar a passé une commande de gros.', u.id, FALSE, '/commandes', '2025-05-13 16:21:00'
FROM users u WHERE u.username = 'admin' ;

INSERT INTO notifications (id, type, titre, message, destinataire_id, lue, lien, created_at)
SELECT '00000000-0000-0000-0000-0000000000df', 'PAIEMENT', 'Paiement reçu', 'Paiement par virement de Sara Berrada confirmé.', u.id, FALSE, '/commandes', '2025-01-04 12:11:00'
FROM users u WHERE u.username = 'gestionnaire' ;

INSERT INTO notifications (id, type, titre, message, destinataire_id, lue, lien, created_at)
SELECT '00000000-0000-0000-0000-0000000000e0', 'STOCK_BAS', 'Alerte : Matières premières', 'Plusieurs matières premières sont en dessous du seuil minimum.', u.id, FALSE, '/matieres', '2025-05-09 08:06:00'
FROM users u WHERE u.username = 'admin' ;

INSERT INTO notifications (id, type, titre, message, destinataire_id, lue, lien, created_at)
SELECT '00000000-0000-0000-0000-0000000000e1', 'RAPPORT', 'Rapport mensuel disponible', 'Le rapport d''activité de mai 2025 est prêt.', u.id, FALSE, '/rapports', '2025-05-14 13:46:00'
FROM users u WHERE u.username = 'gestionnaire' ;

INSERT INTO notifications (id, type, titre, message, destinataire_id, lue, lien, created_at)
SELECT '00000000-0000-0000-0000-0000000000e2', 'NOUVELLE_COMMANDE', 'Commande en attente', 'Houda Guessous a créé une commande de 95 DH.', u.id, FALSE, '/commandes', '2025-03-14 17:32:00'
FROM users u WHERE u.username = 'admin' ;

INSERT INTO notifications (id, type, titre, message, destinataire_id, lue, lien, created_at)
SELECT '00000000-0000-0000-0000-0000000000e3', 'INVENTAIRE', 'Inventaire à finaliser', 'L''inventaire semestriel est toujours en cours.', u.id, FALSE, '/inventaires', '2025-01-13 17:12:00'
FROM users u WHERE u.username = 'gestionnaire' ;

-- -----------------------------------------------------------
-- 18. Update Fournisseur Ratings (from V19 column)
-- -----------------------------------------------------------
UPDATE fournisseurs SET note = 5 WHERE nom = 'Coopérative Tafraout';
UPDATE fournisseurs SET note = 4 WHERE nom = 'Femmes Rurales Sud';
UPDATE fournisseurs SET note = 3 WHERE nom = 'Ferme Bio Atlas';
UPDATE fournisseurs SET note = 5 WHERE nom = 'Verre Plus SARL';
UPDATE fournisseurs SET note = 4 WHERE nom = 'EmbalPak';
UPDATE fournisseurs SET note = 5 WHERE nom = 'Cooperative Taroudant';
UPDATE fournisseurs SET note = 4 WHERE nom = 'Ferme Tissint';
UPDATE fournisseurs SET note = 4 WHERE nom = 'Agri-Bio Souss';
UPDATE fournisseurs SET note = 3 WHERE nom = 'Emballages Modernes';
UPDATE fournisseurs SET note = 4 WHERE nom = 'Plastico Maroc';

-- -----------------------------------------------------------
-- 19. Update Client Soldes
-- -----------------------------------------------------------
UPDATE clients SET solde = 0, date_derniere_commande = '2025-06-15 10:00:00' WHERE nom = 'El Amrani' AND prenom = 'Khalid';
UPDATE clients SET solde = 150.00 WHERE nom = 'Berrada' AND prenom = 'Sara';
UPDATE clients SET solde = 0 WHERE nom = 'Tazi' AND prenom = 'Hicham';
UPDATE clients SET solde = 75.50 WHERE nom = 'Mouline' AND prenom = 'Rachid';
UPDATE clients SET solde = 0 WHERE nom = 'El Fassi' AND prenom = 'Nawal';
UPDATE clients SET solde = 220.00 WHERE nom = 'Benjelloun' AND prenom = 'Othmane';
UPDATE clients SET solde = 95.00 WHERE nom = 'Guessous' AND prenom = 'Houda';
UPDATE clients SET solde = 0 WHERE nom = 'Ait Ali' AND prenom = 'Driss';
UPDATE clients SET solde = 0 WHERE nom = 'El Khayat' AND prenom = 'Samira';
UPDATE clients SET solde = 450.00 WHERE nom = 'bni Lazaar' AND prenom = 'Abdelkader';

-- 20. Update total_achats for Fournisseurs & Clients (skipped for H2 compat)
