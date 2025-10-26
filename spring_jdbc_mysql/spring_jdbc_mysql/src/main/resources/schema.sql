
DROP TABLE IF EXISTS customers;

CREATE TABLE customers (
                           id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                           name VARCHAR(255) NOT NULL,
                           description VARCHAR(500),
                           age INT,
                           course VARCHAR(255),

                           dataCreated TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                           dataUpdated TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);