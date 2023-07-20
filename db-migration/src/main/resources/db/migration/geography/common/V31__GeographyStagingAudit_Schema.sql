DROP TABLE IF EXISTS `Network`.`EmbargoedCountries`;
CREATE TABLE `Network`.`EmbargoedCountries` (
                                                `id` int NOT NULL AUTO_INCREMENT,
                                                `countryId` varchar(35) NOT NULL,
                                                `active` bit NOT NULL,
                                                `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP NOT NULL,
                                                `lastModifiedBy` varchar(128) NOT NULL,
                                                PRIMARY KEY (`id`),
                                                CONSTRAINT `idx_geo_stg_country_id` FOREIGN KEY (countryId) REFERENCES COUNTRY(COUNTRY_ID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO Network.EmbargoedCountries(countryId, active, lastModifiedDate, lastModifiedBy)VALUES
                                                                                               (1893, 1, CURRENT_TIMESTAMP, 'Admin'),
                                                                                               (2054, 1, CURRENT_TIMESTAMP, 'Admin'),
                                                                                               (1950, 1, CURRENT_TIMESTAMP, 'Admin'),
                                                                                               (1963, 1, CURRENT_TIMESTAMP, 'Admin');