-- Network.RegistrationDetails definition

DROP TABLE IF EXISTS `RegistrationDetails`;

CREATE TABLE `RegistrationDetails` (
   `RegistrationId` varchar(64) NOT NULL,
   `InttraCompanyId` int(11) NOT NULL,
   `UserId` varchar(128) NOT NULL,
   `Status` varchar(32) NOT NULL,
   `Registrationdate` datetime DEFAULT CURRENT_TIMESTAMP,
   `OFACStatus` varchar(64) DEFAULT NULL,
   `OFACCheckDateTime` datetime DEFAULT NULL,
   `CompanyCreationDateTime` datetime DEFAULT NULL,
    PRIMARY KEY (`RegistrationId`),
    UNIQUE KEY `UNQ_INTTRA_COMPANY_ID` (`InttraCompanyId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX idx_reg_details_inttracompanyid ON RegistrationDetails(InttraCompanyId);

