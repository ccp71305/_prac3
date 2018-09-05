-- New Module for Rates Application

INSERT INTO `Module` (`code`,`rootPath`,`description`,`lastModifiedDate`,`lastModifiedBy`)
  VALUES ('Rates', 'rates', 'Module for Rates Application','2018-08-02 00:00:00','Admin');

INSERT INTO `Entitlement` (`networkParticipantId`, `module`, `effectiveStartDt`, `lastModifiedBy`, `lastModifiedDt`)
  VALUES ('119', 'Rates', '2018-08-02 00:00:00', 'Admin', '2018-08-02 00:00:00');