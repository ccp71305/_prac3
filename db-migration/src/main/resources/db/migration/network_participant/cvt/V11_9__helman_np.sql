INSERT INTO `NetworkParticipant` (`Id`,`globalId`,`name`,`name1`,`name2`,`registered`,`globalParentId`,`status`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`)
VALUES (200,NULL,'Hellmann Worldwide Logistics Air & Sea GmbH & Co. KG',NULL,NULL,1,NULL,'Active','2017-08-18 12:00:00','Admin','2017-08-18 12:00:00','Admin');
INSERT INTO `NetworkParticipant` (`Id`,`globalId`,`name`,`name1`,`name2`,`registered`,`globalParentId`,`status`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`)
VALUES (201,NULL,'Hellmann Worldwide Logistics GmbH & Co KG(Bremen)',NULL,NULL,1,NULL,'Active','2017-08-18 12:00:00','Admin','2017-08-18 12:00:00','Admin');
INSERT INTO `NetworkParticipant` (`Id`,`globalId`,`name`,`name1`,`name2`,`registered`,`globalParentId`,`status`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`)
VALUES (202,NULL,'Hellmann Worldwide Logistics, Inc (LAX)',NULL,NULL,1,NULL,'Active','2017-08-18 12:00:00','Admin','2017-08-18 12:00:00','Admin');
INSERT INTO `NetworkParticipant` (`Id`,`globalId`,`name`,`name1`,`name2`,`registered`,`globalParentId`,`status`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`)
VALUES (203,NULL,'Hellmann Worldwide Logistics (South Africa)',NULL,NULL,1,NULL,'Active','2017-08-18 12:00:00','Admin','2017-08-18 12:00:00','Admin');
INSERT INTO `NetworkParticipant` (`Id`,`globalId`,`name`,`name1`,`name2`,`registered`,`globalParentId`,`status`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`)
VALUES (204,NULL,'Hellmann Worldwide Logistics, Inc (MIA)',NULL,NULL,1,NULL,'Active','2017-08-18 12:00:00','Admin','2017-08-18 12:00:00','Admin');
INSERT INTO `NetworkParticipant` (`Id`,`globalId`,`name`,`name1`,`name2`,`registered`,`globalParentId`,`status`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`)
VALUES (205,NULL,'Hellmann Worldwide Logistics GmbH & Co KG',NULL,NULL,1,NULL,'Active','2017-08-18 12:00:00','Admin','2017-08-18 12:00:00','Admin');
INSERT INTO `NetworkParticipant` (`Id`,`globalId`,`name`,`name1`,`name2`,`registered`,`globalParentId`,`status`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`)
VALUES (206,NULL,'Hellmann Worldwide Logistics (HQ) Miami',NULL,NULL,1,NULL,'Active','2017-08-18 12:00:00','Admin','2017-08-18 12:00:00','Admin');

INSERT INTO `Address` (`Id`,`NetworkParticipantId`,`type`,`street1`,`street2`,`street3`,`postalCode`,`city`,`subdivision`,`country`,`latitude`,`longitude`,`geoLocationId`,`url`,`lastModifiedDate`,`lastModifiedBy`)
VALUES (NULL,200,'Primary','Industriestrasse 100',NULL,NULL,'21107','Hamburg',NULL,'Germany',NULL,NULL,'DEHAM',NULL,'2017-11-06 00:00:00','Admin');
INSERT INTO `Address` (`Id`,`NetworkParticipantId`,`type`,`street1`,`street2`,`street3`,`postalCode`,`city`,`subdivision`,`country`,`latitude`,`longitude`,`geoLocationId`,`url`,`lastModifiedDate`,`lastModifiedBy`)
VALUES (NULL,201,'Primary','Ludwig-Erhard-Strasse 7',NULL,NULL,'28197','Bremen','Baden-Wurttemberg','Germany',NULL,NULL,'DERME',NULL,'2017-11-06 00:00:00','Admin');
INSERT INTO `Address` (`Id`,`NetworkParticipantId`,`type`,`street1`,`street2`,`street3`,`postalCode`,`city`,`subdivision`,`country`,`latitude`,`longitude`,`geoLocationId`,`url`,`lastModifiedDate`,`lastModifiedBy`)
VALUES (NULL,202,'Primary','2270 East 220th Street',NULL,NULL,'90810','Carson','CA','United States',NULL,NULL,'USCRU',NULL,'2017-11-06 00:00:00','Admin');
INSERT INTO `Address` (`Id`,`NetworkParticipantId`,`type`,`street1`,`street2`,`street3`,`postalCode`,`city`,`subdivision`,`country`,`latitude`,`longitude`,`geoLocationId`,`url`,`lastModifiedDate`,`lastModifiedBy`)
VALUES (NULL,203,'Primary','48 Electron Ave','Isando','Kempton Park','1620','Johannesburg','Gauteng','South Africa',NULL,NULL,'ZAJNB',NULL,'2017-11-06 00:00:00','Admin');
INSERT INTO `Address` (`Id`,`NetworkParticipantId`,`type`,`street1`,`street2`,`street3`,`postalCode`,`city`,`subdivision`,`country`,`latitude`,`longitude`,`geoLocationId`,`url`,`lastModifiedDate`,`lastModifiedBy`)
VALUES (NULL,204,'Primary','10450 Doral Boulevard',NULL,NULL,'33178','Doral','FL','United States',NULL,NULL,'USPDQ',NULL,'2017-11-06 00:00:00','Admin');
INSERT INTO `Address` (`Id`,`NetworkParticipantId`,`type`,`street1`,`street2`,`street3`,`postalCode`,`city`,`subdivision`,`country`,`latitude`,`longitude`,`geoLocationId`,`url`,`lastModifiedDate`,`lastModifiedBy`)
VALUES (NULL,205,'Primary','Elbestrasse 1,',NULL,NULL,'49090','Osnabruck',NULL,'Germany',NULL,NULL,'DEOSN',NULL,'2017-11-06 00:00:00','Admin');
INSERT INTO `Address` (`Id`,`NetworkParticipantId`,`type`,`street1`,`street2`,`street3`,`postalCode`,`city`,`subdivision`,`country`,`latitude`,`longitude`,`geoLocationId`,`url`,`lastModifiedDate`,`lastModifiedBy`)
VALUES (NULL,206,'Primary','10450 Doral Boulevard',NULL,NULL,'33178','Doral','FL','United States',NULL,NULL,'USPDQ',NULL,'2017-11-06 00:00:00','Admin');

INSERT INTO `NetworkFunction` (`NetworkParticipantId`,`functionCode`,`active`,`lastModifiedDate`,`lastModifiedBy`) VALUES (200,'Forwarder',1,'2017-08-18 12:00:00','Admin');
INSERT INTO `NetworkFunction` (`NetworkParticipantId`,`functionCode`,`active`,`lastModifiedDate`,`lastModifiedBy`) VALUES (201,'Forwarder',1,'2017-08-18 12:00:00','Admin');
INSERT INTO `NetworkFunction` (`NetworkParticipantId`,`functionCode`,`active`,`lastModifiedDate`,`lastModifiedBy`) VALUES (202,'Forwarder',1,'2017-08-18 12:00:00','Admin');
INSERT INTO `NetworkFunction` (`NetworkParticipantId`,`functionCode`,`active`,`lastModifiedDate`,`lastModifiedBy`) VALUES (203,'Forwarder',1,'2017-08-18 12:00:00','Admin');
INSERT INTO `NetworkFunction` (`NetworkParticipantId`,`functionCode`,`active`,`lastModifiedDate`,`lastModifiedBy`) VALUES (204,'Forwarder',1,'2017-08-18 12:00:00','Admin');
INSERT INTO `NetworkFunction` (`NetworkParticipantId`,`functionCode`,`active`,`lastModifiedDate`,`lastModifiedBy`) VALUES (205,'Forwarder',1,'2017-08-18 12:00:00','Admin');
INSERT INTO `NetworkFunction` (`NetworkParticipantId`,`functionCode`,`active`,`lastModifiedDate`,`lastModifiedBy`) VALUES (206,'Forwarder',1,'2017-08-18 12:00:00','Admin');

INSERT INTO `Identifier` (`NetworkParticipantId`,`type`,`effectiveFrom`,`effectiveUntil`,`value`,`lastModifiedDate`,`lastModifiedBy`) VALUES
(200,'inttraCompanyId','2017-01-01 12:00:00',NULL,'802998','2017-08-18 12:00:00','Admin');
INSERT INTO `Identifier` (`NetworkParticipantId`,`type`,`effectiveFrom`,`effectiveUntil`,`value`,`lastModifiedDate`,`lastModifiedBy`) VALUES
(201,'inttraCompanyId','2017-01-01 12:00:00',NULL,'804104','2017-08-18 12:00:00','Admin');
INSERT INTO `Identifier` (`NetworkParticipantId`,`type`,`effectiveFrom`,`effectiveUntil`,`value`,`lastModifiedDate`,`lastModifiedBy`) VALUES
(202,'inttraCompanyId','2017-01-01 12:00:00',NULL,'804142','2017-08-18 12:00:00','Admin');
INSERT INTO `Identifier` (`NetworkParticipantId`,`type`,`effectiveFrom`,`effectiveUntil`,`value`,`lastModifiedDate`,`lastModifiedBy`) VALUES
(203,'inttraCompanyId','2017-01-01 12:00:00',NULL,'805363','2017-08-18 12:00:00','Admin');
INSERT INTO `Identifier` (`NetworkParticipantId`,`type`,`effectiveFrom`,`effectiveUntil`,`value`,`lastModifiedDate`,`lastModifiedBy`) VALUES
(204,'inttraCompanyId','2017-01-01 12:00:00',NULL,'807176','2017-08-18 12:00:00','Admin');
INSERT INTO `Identifier` (`NetworkParticipantId`,`type`,`effectiveFrom`,`effectiveUntil`,`value`,`lastModifiedDate`,`lastModifiedBy`) VALUES
(205,'inttraCompanyId','2017-01-01 12:00:00',NULL,'828226','2017-08-18 12:00:00','Admin');
INSERT INTO `Identifier` (`NetworkParticipantId`,`type`,`effectiveFrom`,`effectiveUntil`,`value`,`lastModifiedDate`,`lastModifiedBy`) VALUES
(206,'inttraCompanyId','2017-01-01 12:00:00',NULL,'844759','2017-08-18 12:00:00','Admin');


INSERT INTO Connections
(globalNetworkParticipantId, sourceNetworkParticipantId, targetNetworkParticipantId, module, `type`, active, lastModifiedDate, lastModifiedBy)
VALUES(200, 200, 29, 'cam', 'carrier', 1, '2017-09-22 15:45:01.000', NULL);
INSERT INTO Connections
(globalNetworkParticipantId, sourceNetworkParticipantId, targetNetworkParticipantId, module, `type`, active, lastModifiedDate, lastModifiedBy)
VALUES(200, 200, 71, 'cam', 'carrier', 1, '2017-09-22 15:45:01.000', NULL);
INSERT INTO Connections
(globalNetworkParticipantId, sourceNetworkParticipantId, targetNetworkParticipantId, module, `type`, active, lastModifiedDate, lastModifiedBy)
VALUES(200, 200, 30, 'cam', 'carrier', 1, '2017-09-22 15:45:01.000', NULL);
INSERT INTO Connections
(globalNetworkParticipantId, sourceNetworkParticipantId, targetNetworkParticipantId, module, `type`, active, lastModifiedDate, lastModifiedBy)
VALUES(200, 200, 31, 'cam', 'carrier', 1, '2017-09-22 15:45:01.000', NULL);
INSERT INTO Connections
(globalNetworkParticipantId, sourceNetworkParticipantId, targetNetworkParticipantId, module, `type`, active, lastModifiedDate, lastModifiedBy)
VALUES(200, 200, 32, 'cam', 'carrier', 1, '2017-09-22 15:45:01.000', NULL);
INSERT INTO Connections
(globalNetworkParticipantId, sourceNetworkParticipantId, targetNetworkParticipantId, module, `type`, active, lastModifiedDate, lastModifiedBy)
VALUES(200, 200, 33, 'cam', 'carrier', 1, '2017-09-22 15:45:01.000', NULL);

UPDATE `NetworkParticipant` SET `headquarter` = 1 WHERE `Id` = 200;