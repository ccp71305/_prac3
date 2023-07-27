DROP TABLE IF EXISTS `Network`.`EmbargoedCountry`;
CREATE TABLE `Network`.`EmbargoedCountry` (
                                                `id` int NOT NULL AUTO_INCREMENT,
                                                `countryId` int NOT NULL,
                                                `active` bit NOT NULL,
                                                `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP NOT NULL,
                                                `lastModifiedBy` varchar(128) NOT NULL,
                                                PRIMARY KEY (`id`),
                                                KEY `idx_embgd_country_id` (`countryId`),
                                                CONSTRAINT `fk_embgd_country_id` FOREIGN KEY (countryId) REFERENCES Network.Country (Id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO Network.EmbargoedCountry(countryId, active, lastModifiedDate, lastModifiedBy)VALUES
                                                                                               (1893, 1, CURRENT_TIMESTAMP, 'Admin'),
                                                                                               (2054, 1, CURRENT_TIMESTAMP, 'Admin'),
                                                                                               (1950, 1, CURRENT_TIMESTAMP, 'Admin'),
                                                                                               (1963, 1, CURRENT_TIMESTAMP, 'Admin');
