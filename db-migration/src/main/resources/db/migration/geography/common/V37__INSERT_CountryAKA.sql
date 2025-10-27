-- ION-13731_Add_alternative_country_names for Vietnam and South Korea

INSERT INTO `Network`.`CountryAKA`
(`countryReferenceId`, `alternativeName`, `active`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`)
VALUES(2083, 'VIETNAM', 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');

INSERT INTO `Network`.`CountryAKA`
(`countryReferenceId`, `alternativeName`, `active`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`)
VALUES(1964, 'KOREA, SOUTH', 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');