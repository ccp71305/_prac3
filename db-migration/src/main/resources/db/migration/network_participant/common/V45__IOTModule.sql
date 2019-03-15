-- New Module for IOT Application

INSERT INTO `Module` (`code`,`rootPath`,`description`,`lastModifiedDate`,`lastModifiedBy`)
  VALUES ('IOT', 'iot', 'Module for IOT Application', NOW(), 'Admin');

INSERT INTO `Entitlement` (`networkParticipantId`, `module`, `effectiveStartDt`, `lastModifiedBy`, `lastModifiedDt`)
  VALUES ('119', 'IOT', NOW(), 'Admin', NOW());