-- Creation des tables du station-service (executee une seule fois par Flyway)
CREATE TABLE station (
                         id        INT AUTO_INCREMENT PRIMARY KEY,
                         nom       VARCHAR(255) NOT NULL,
                         adresse   VARCHAR(255),
                         latitude  DOUBLE NOT NULL,
                         longitude DOUBLE NOT NULL
);

CREATE TABLE borne (
                       id           INT AUTO_INCREMENT PRIMARY KEY,
                       code         VARCHAR(255) NOT NULL UNIQUE,
                       type         ENUM('TYPE2', 'CCS', 'CHADEMO'),
                       puissance_kw DOUBLE NOT NULL,
                       statut       ENUM('DISPONIBLE', 'OCCUPEE', 'EN_PANNE'),
                       station_id   INT,
                       CONSTRAINT fk_borne_station FOREIGN KEY (station_id) REFERENCES station (id)
);