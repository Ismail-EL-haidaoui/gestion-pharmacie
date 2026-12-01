-- =====================================================
-- Base de données : Gestion d'une pharmacie (MERISE -> MLD -> MySQL)
-- =====================================================
DROP DATABASE IF EXISTS pharmacie_db;
CREATE DATABASE pharmacie_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE pharmacie_db;

-- ---------- Super-entité USER et ses 3 sous-types (XT) ----------
CREATE TABLE users (
    id_user    INT AUTO_INCREMENT PRIMARY KEY,
    nom        VARCHAR(100) NOT NULL,
    telephone  VARCHAR(20),
    adresse    VARCHAR(255)
) ENGINE=InnoDB;

CREATE TABLE client (
    id_user       INT PRIMARY KEY,
    prenom_client VARCHAR(100) NOT NULL,
    CONSTRAINT fk_client_user FOREIGN KEY (id_user) REFERENCES users(id_user) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE utilisateur (
    id_user            INT PRIMARY KEY,
    prenom_utilisateur VARCHAR(100) NOT NULL,
    login              VARCHAR(50)  NOT NULL UNIQUE,
    mot_de_passe       VARCHAR(255) NOT NULL,      -- hash SHA-256
    role               ENUM('ADMIN','PHARMACIEN') NOT NULL DEFAULT 'PHARMACIEN',
    CONSTRAINT fk_utilisateur_user FOREIGN KEY (id_user) REFERENCES users(id_user) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE fournisseur (
    id_user           INT PRIMARY KEY,
    email_fournisseur VARCHAR(150),
    CONSTRAINT fk_fournisseur_user FOREIGN KEY (id_user) REFERENCES users(id_user) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------- Médicaments ----------
CREATE TABLE categorie (
    id_categorie      INT AUTO_INCREMENT PRIMARY KEY,
    libelle_categorie VARCHAR(100) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE medicament (
    id_medicament  INT AUTO_INCREMENT PRIMARY KEY,
    nom_medicament VARCHAR(150) NOT NULL,
    description    TEXT,
    prix_unitaire  DECIMAL(10,2) NOT NULL CHECK (prix_unitaire >= 0),
    quantite_stock INT NOT NULL DEFAULT 0 CHECK (quantite_stock >= 0),
    seuil_minimal  INT NOT NULL DEFAULT 10 CHECK (seuil_minimal >= 0),
    id_categorie   INT NOT NULL,
    CONSTRAINT fk_med_cat FOREIGN KEY (id_categorie) REFERENCES categorie(id_categorie)
) ENGINE=InnoDB;

-- ---------- Ventes ----------
CREATE TABLE vente (
    id_vente       INT AUTO_INCREMENT PRIMARY KEY,
    date_vente     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    montant_total  DECIMAL(10,2) NOT NULL DEFAULT 0,
    id_client      INT NOT NULL,
    id_utilisateur INT NOT NULL,
    CONSTRAINT fk_vente_client FOREIGN KEY (id_client)      REFERENCES client(id_user),
    CONSTRAINT fk_vente_user   FOREIGN KEY (id_utilisateur) REFERENCES utilisateur(id_user)
) ENGINE=InnoDB;

-- Association CONTENIR (Vente 1,N -- Medicament 0,N)
CREATE TABLE contenir (
    id_vente        INT NOT NULL,
    id_medicament   INT NOT NULL,
    quantite_vendue INT NOT NULL CHECK (quantite_vendue > 0),
    prix_vente      DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (id_vente, id_medicament),
    CONSTRAINT fk_contenir_vente FOREIGN KEY (id_vente)      REFERENCES vente(id_vente) ON DELETE CASCADE,
    CONSTRAINT fk_contenir_med   FOREIGN KEY (id_medicament) REFERENCES medicament(id_medicament)
) ENGINE=InnoDB;

-- ---------- Approvisionnements ----------
CREATE TABLE approvisionnement (
    id_approvisionnement   INT AUTO_INCREMENT PRIMARY KEY,
    date_approvisionnement DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reference_bon          VARCHAR(50),
    id_fournisseur         INT NOT NULL,
    id_utilisateur         INT NOT NULL,
    CONSTRAINT fk_appro_four FOREIGN KEY (id_fournisseur) REFERENCES fournisseur(id_user),
    CONSTRAINT fk_appro_user FOREIGN KEY (id_utilisateur) REFERENCES utilisateur(id_user)
) ENGINE=InnoDB;

-- Association INCLURE (Approvisionnement 1,N -- Medicament 0,N)
CREATE TABLE inclure (
    id_approvisionnement INT NOT NULL,
    id_medicament        INT NOT NULL,
    quantite_recue       INT NOT NULL CHECK (quantite_recue > 0),
    prix_achat           DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (id_approvisionnement, id_medicament),
    CONSTRAINT fk_inclure_appro FOREIGN KEY (id_approvisionnement) REFERENCES approvisionnement(id_approvisionnement) ON DELETE CASCADE,
    CONSTRAINT fk_inclure_med   FOREIGN KEY (id_medicament)        REFERENCES medicament(id_medicament)
) ENGINE=InnoDB;

-- =====================================================
-- Données de test
-- =====================================================
-- Compte administrateur : login = admin / mot de passe = admin123
INSERT INTO users(nom, telephone, adresse) VALUES ('Administrateur', '0600000000', 'Casablanca');
INSERT INTO utilisateur(id_user, prenom_utilisateur, login, mot_de_passe, role)
VALUES (LAST_INSERT_ID(), 'Admin', 'admin', SHA2('admin123', 256), 'ADMIN');

-- Client par défaut pour les ventes au comptoir
INSERT INTO users(nom, telephone, adresse) VALUES ('Client', NULL, NULL);
INSERT INTO client(id_user, prenom_client) VALUES (LAST_INSERT_ID(), 'Passager');

INSERT INTO users(nom, telephone, adresse) VALUES ('Pharma Distribution', '0522000000', 'Casablanca');
INSERT INTO fournisseur(id_user, email_fournisseur) VALUES (LAST_INSERT_ID(), 'contact@pharmadistribution.ma');

INSERT INTO categorie(libelle_categorie) VALUES ('Antalgique'), ('Antibiotique'), ('Anti-inflammatoire'), ('Vitamines'), ('Antiallergique');

INSERT INTO medicament(nom_medicament, description, prix_unitaire, quantite_stock, seuil_minimal, id_categorie) VALUES
('Doliprane 1000mg', 'Paracétamol - boîte de 8', 12.50, 100, 20, 1),
('Amoxicilline 500mg', 'Antibiotique - boîte de 12', 35.00, 8, 15, 2),
('Ibuprofène 400mg', 'Anti-inflammatoire - boîte de 20', 18.90, 60, 20, 3),
('Vitamine C 1000', 'Comprimés effervescents', 25.00, 5, 10, 4),
('Cetirizine 10mg', 'Antiallergique - boîte de 10', 22.00, 40, 10, 5);
