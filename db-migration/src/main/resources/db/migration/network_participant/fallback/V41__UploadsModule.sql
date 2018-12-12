-- New Module for Rates Application

INSERT INTO `Module` (`code`,`rootPath`,`description`,`lastModifiedDate`,`lastModifiedBy`)
  VALUES ('Uploads', 'uploads', 'Module for Appian Way Uploads Application','2018-12-07 00:00:00','Admin');

INSERT INTO `Entitlement` (`networkParticipantId`, `module`, `effectiveStartDt`, `lastModifiedBy`, `lastModifiedDt`)
  VALUES ('119', 'Uploads', '2018-12-07 00:00:00', 'Admin', '2018-12-07 00:00:00');