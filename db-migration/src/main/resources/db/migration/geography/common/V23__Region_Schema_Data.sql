-- network.Region definition

DROP TABLE IF EXISTS Network.Region;
CREATE TABLE `Region` (
                          `Id` int(11) NOT NULL AUTO_INCREMENT,
                          `name` varchar(128) NOT NULL,
                          `provider` varchar(128) NOT NULL,
                          `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
                          `createdBy` varchar(35) DEFAULT NULL,
                          `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
                          `lastModifiedBy` varchar(35) DEFAULT NULL,
                          PRIMARY KEY (`Id`),
                          Key `name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

INSERT INTO Network.Region (name, provider, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES('US', 'PAYCARGO', CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');
