CREATE TABLE tarif (
                       id                      INT AUTO_INCREMENT PRIMARY KEY,
                       prix_kwh_heures_pleines DOUBLE NOT NULL,
                       prix_kwh_heures_creuses DOUBLE NOT NULL
);

-- Tarif par defaut (une seule ligne, modifiable par l'ADMIN)
INSERT INTO tarif (prix_kwh_heures_pleines, prix_kwh_heures_creuses) VALUES (0.45, 0.30);

CREATE TABLE facture (
                         id            INT AUTO_INCREMENT PRIMARY KEY,
                         session_id    INT NOT NULL UNIQUE,
                         user_id       INT NOT NULL,
                         energie_kwh   DOUBLE NOT NULL,
                         montant       DOUBLE NOT NULL,
                         date_emission DATETIME NOT NULL,
                         tarif_id      INT NOT NULL,
                         CONSTRAINT fk_facture_tarif FOREIGN KEY (tarif_id) REFERENCES tarif (id)
);