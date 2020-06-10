-- New Module for Value Added Service Application

INSERT INTO `Module` (`code`,`rootPath`,`description`,`lastModifiedDate`,`lastModifiedBy`)
  VALUES ('VAS', 'vas', 'Module for Value Added Service Application',NOW(),'Admin');

INSERT INTO `Entitlement` (`networkParticipantId`, `module`, `effectiveStartDt`, `lastModifiedBy`, `lastModifiedDt`)
  VALUES ('119', 'VAS', NOW(), 'Admin', NOW());