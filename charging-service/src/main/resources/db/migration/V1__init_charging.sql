CREATE TABLE vehicule (
                          id               INT AUTO_INCREMENT PRIMARY KEY,
                          user_id          INT NOT NULL,
                          immatriculation  VARCHAR(50) NOT NULL UNIQUE,
                          modele           VARCHAR(255) NOT NULL,
                          capacite_kwh     DOUBLE NOT NULL
);

CREATE TABLE session_recharge (
                                  id           INT AUTO_INCREMENT PRIMARY KEY,
                                  user_id      INT NOT NULL,
                                  vehicule_id  INT NOT NULL,
                                  borne_id     INT NOT NULL,
                                  debut        DATETIME NOT NULL,
                                  fin          DATETIME,
                                  energie_kwh  DOUBLE NOT NULL,
                                  statut       ENUM('EN_COURS', 'TERMINEE') NOT NULL,
                                  CONSTRAINT fk_session_vehicule FOREIGN KEY (vehicule_id) REFERENCES vehicule (id)
);