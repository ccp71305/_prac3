
INSERT INTO `networkparticipant` (`Id`,`globalId`,`name`,`name1`,`name2`,`registered`,`globalParentId`,`status`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`) VALUES (190,'50828','JAS Worldwide Management Inc. (Atlanta)','JAS Worldwide Management Inc.','(Atlanta)',1,NULL,'Active','2017-08-18 12:00:00','Admin','2017-08-18 12:00:00','Admin');
INSERT INTO `networkparticipant` (`Id`,`globalId`,`name`,`name1`,`name2`,`registered`,`globalParentId`,`status`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`) VALUES (191,'50828','JAS Forwarding (Netherlands) BV','JAS Forwarding (Netherlands) BV',NULL,1,190,'Active','2017-08-18 12:00:00','Admin','2017-08-18 12:00:00','Admin');
INSERT INTO `networkparticipant` (`Id`,`globalId`,`name`,`name1`,`name2`,`registered`,`globalParentId`,`status`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`) VALUES (192,'50828','JAS Forwarding (HK) Ltd','JAS Forwarding (HK) Ltd',NULL,1,190,'Active','2017-08-18 12:00:00','Admin','2017-08-18 12:00:00','Admin');
INSERT INTO `networkparticipant` (`Id`,`globalId`,`name`,`name1`,`name2`,`registered`,`globalParentId`,`status`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`) VALUES (193,'50828','JAS Forwarding Ecuador S.A. (Quito)','JAS Forwarding Ecuador S.A. (Quito)',NULL,1,190,'Active','2017-08-18 12:00:00','Admin','2017-08-18 12:00:00','Admin');

INSERT INTO `address` (`Id`,`NetworkParticipantId`,`type`,`street1`,`street2`,`street3`,`city`,`subdivision`,`country`,`latitude`,`longitude`,`geoLocationId`,`url`,`lastModifiedDate`,`lastModifiedBy`) VALUES (12,191,'Primary','Shannonweg 11','Noord-Holland','1118LA','Schiphol',NULL,'Netherlands',NULL,NULL,'NLSPL',NULL,'2017-08-22 00:00:00','Admin');
INSERT INTO `address` (`Id`,`NetworkParticipantId`,`type`,`street1`,`street2`,`street3`,`city`,`subdivision`,`country`,`latitude`,`longitude`,`geoLocationId`,`url`,`lastModifiedDate`,`lastModifiedBy`) VALUES (13,192,'Primary','223/F, THE OCTAGON,','6 SHA TSUI ROAD TSUEN WAN N.T.',NULL,'Hong Kong','','Hong Kong',NULL,NULL,'HKHKG',NULL,'2017-08-22 00:00:00','Admin');
INSERT INTO `address` (`Id`,`NetworkParticipantId`,`type`,`street1`,`street2`,`street3`,`city`,`subdivision`,`country`,`latitude`,`longitude`,`geoLocationId`,`url`,`lastModifiedDate`,`lastModifiedBy`) VALUES (14,193,'Primary','Carlos Guerrero N33 - 107,','Y Jose Bosmediano,',NULL,'Quito','','Ecuador',NULL,NULL,'ECUIO',NULL,'2017-08-22 00:00:00','Admin');
INSERT INTO `address` (`Id`,`NetworkParticipantId`,`type`,`street1`,`street2`,`street3`,`city`,`subdivision`,`country`,`latitude`,`longitude`,`geoLocationId`,`url`,`lastModifiedDate`,`lastModifiedBy`) VALUES (15,190,'Primary','6195 Barfield Road',NULL,NULL,'30328','Atlanta','Georgia','USA',NULL,'USATL',NULL,'2017-08-22 00:00:00','Admin');

INSERT INTO `networkfunction` (`networkParticipantId`,`functionCode`,`active`,`lastModifiedDate`,`lastModifiedBy`) VALUES (190,'Forwarder',1,'2017-08-18 12:00:00','Admin');
INSERT INTO `networkfunction` (`networkParticipantId`,`functionCode`,`active`,`lastModifiedDate`,`lastModifiedBy`) VALUES (191,'Forwarder',1,'2017-08-18 12:00:00','Admin');
INSERT INTO `networkfunction` (`networkParticipantId`,`functionCode`,`active`,`lastModifiedDate`,`lastModifiedBy`) VALUES (192,'Forwarder',1,'2017-08-18 12:00:00','Admin');
INSERT INTO `networkfunction` (`networkParticipantId`,`functionCode`,`active`,`lastModifiedDate`,`lastModifiedBy`) VALUES (193,'Forwarder',1,'2017-08-18 12:00:00','Admin');

INSERT INTO `identifier` (`NetworkParticipantId`,`type`,`effectiveFrom`,`effectiveUntil`,`value`,`lastModifiedDate`,`lastModifiedBy`) VALUES (190,'inttraCompanyId','2017-01-01 12:00:00',NULL,'834286','2017-08-18 12:00:00','Admin');
INSERT INTO `identifier` (`NetworkParticipantId`,`type`,`effectiveFrom`,`effectiveUntil`,`value`,`lastModifiedDate`,`lastModifiedBy`) VALUES (191,'inttraCompanyId','2017-01-01 12:00:00',NULL,'806707','2017-08-18 12:00:00','Admin');
INSERT INTO `identifier` (`NetworkParticipantId`,`type`,`effectiveFrom`,`effectiveUntil`,`value`,`lastModifiedDate`,`lastModifiedBy`) VALUES (192,'inttraCompanyId','2017-01-01 12:00:00',NULL,'809056','2017-08-18 12:00:00','Admin');
INSERT INTO `identifier` (`NetworkParticipantId`,`type`,`effectiveFrom`,`effectiveUntil`,`value`,`lastModifiedDate`,`lastModifiedBy`) VALUES (193,'inttraCompanyId','2017-01-01 12:00:00',NULL,'810761','2017-08-18 12:00:00','Admin');

INSERT INTO Network.Connections
(globalNetworkParticipantId, sourceNetworkParticipantId, targetNetworkParticipantId, module, `type`, active, lastModifiedDate, lastModifiedBy)
VALUES(190, 190, 120, 'cam', 'carrier', 1, '2017-09-22 15:45:01.000', NULL);
INSERT INTO Network.Connections
(globalNetworkParticipantId, sourceNetworkParticipantId, targetNetworkParticipantId, module, `type`, active, lastModifiedDate, lastModifiedBy)
VALUES(190, 190, 121, 'cam', 'carrier', 1, '2017-09-22 15:45:01.000', NULL);
INSERT INTO Network.Connections
(globalNetworkParticipantId, sourceNetworkParticipantId, targetNetworkParticipantId, module, `type`, active, lastModifiedDate, lastModifiedBy)
VALUES(190, 190, 123, 'cam', 'carrier', 1, '2017-09-22 15:45:01.000', NULL);
INSERT INTO Network.Connections
(globalNetworkParticipantId, sourceNetworkParticipantId, targetNetworkParticipantId, module, `type`, active, lastModifiedDate, lastModifiedBy)
VALUES(190, 190, 124, 'cam', 'carrier', 1, '2017-09-22 15:45:01.000', NULL);
INSERT INTO Network.Connections
(globalNetworkParticipantId, sourceNetworkParticipantId, targetNetworkParticipantId, module, `type`, active, lastModifiedDate, lastModifiedBy)
VALUES(190, 190, 125, 'cam', 'carrier', 1, '2017-09-22 15:45:01.000', NULL);
INSERT INTO Network.Connections
(globalNetworkParticipantId, sourceNetworkParticipantId, targetNetworkParticipantId, module, `type`, active, lastModifiedDate, lastModifiedBy)
VALUES(190, 190, 126, 'cam', 'carrier', 1, '2017-09-22 15:45:01.000', NULL);