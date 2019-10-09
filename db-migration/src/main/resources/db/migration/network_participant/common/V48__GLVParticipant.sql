
/* Table structure for GLVParticipant*/
DROP TABLE IF EXISTS `GLVParticipant`;

CREATE TABLE `GLVParticipant` (
    `Id` int(11) NOT NULL AUTO_INCREMENT,
    `inttraCompanyId` VARCHAR(25) NOT NULL,
    `active` tinyint(1) DEFAULT NULL,
    `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
    `lastModifiedBy` varchar(35) DEFAULT NULL,
    PRIMARY KEY (`Id`)
)ENGINE=InnoDB;
