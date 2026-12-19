CREATE TABLE notification (
                              id        INT AUTO_INCREMENT PRIMARY KEY,
                              user_id   INT NOT NULL,
                              email     VARCHAR(255) NOT NULL,
                              message   VARCHAR(1000) NOT NULL,
                              lue       BOOLEAN NOT NULL DEFAULT FALSE,
                              date      DATETIME NOT NULL
);