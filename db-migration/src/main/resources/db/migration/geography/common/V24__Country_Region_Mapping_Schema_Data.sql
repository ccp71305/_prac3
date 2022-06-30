DROP TABLE IF EXISTS `CountryRegionMapping`;
CREATE TABLE `CountryRegionMapping` (
                                        `Id` int(11) NOT NULL AUTO_INCREMENT,
                                        `countryId` int(11) NOT NULL,
                                        `regionId` int(11) NOT NULL,
                                        `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
                                        `createdBy` varchar(35) DEFAULT NULL,
                                        `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
                                        `lastModifiedBy` varchar(35) DEFAULT NULL,
                                        PRIMARY KEY (`Id`),
                                        CONSTRAINT `CountryRegionMapping_Ifbk_Country` FOREIGN KEY (`countryId`) REFERENCES `Country` (`Id`),
                                        CONSTRAINT `CountryRegionMapping_Ifbk_Region` FOREIGN KEY (`regionId`) REFERENCES `Region` (`Id`)

) ENGINE=InnoDB DEFAULT CHARSET=utf8;


-- Adding region for Paycargo
INSERT INTO Network.CountryRegionMapping (countryId, regionId, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES((SELECT Id FROM Network.Country WHERE standardName = 'UNITED STATES'), (SELECT Id FROM Network.Region WHERE name = 'US' and provider = 'PAYCARGO'), CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');




