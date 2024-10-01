DROP TABLE IF EXISTS `CompanyDomainWhitelist`;

CREATE TABLE `CompanyDomainWhitelist`
(
    `id`               int(40)      NOT NULL AUTO_INCREMENT,
    `inttraCompanyId`  int(11)      NOT NULL,
    `domain`           VARCHAR(100) NOT NULL,
    `lastModifiedDate` datetime    DEFAULT CURRENT_TIMESTAMP,
    `lastModifiedBy`   varchar(35) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY (`inttraCompanyId`, `domain`),
    CONSTRAINT `CompanyDomainWhitelist_NP_fk` FOREIGN KEY (`inttraCompanyId`) REFERENCES `NetworkParticipant` (`inttraCompanyId`)

)