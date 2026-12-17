-- Table des utilisateurs (users, car "user" est un mot reserve en SQL)
CREATE TABLE users (
                       id       INT AUTO_INCREMENT PRIMARY KEY,
                       email    VARCHAR(255) NOT NULL UNIQUE,
                       password VARCHAR(255) NOT NULL,
                       role     ENUM('USER', 'ADMIN') NOT NULL
);