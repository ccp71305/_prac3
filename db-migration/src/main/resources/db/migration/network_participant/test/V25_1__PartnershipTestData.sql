Insert INTO Network.ParticipantPartnerships Values (119, 190, null, NULL);

INSERT INTO `NetworkParticipant` (`Id`,`globalId`,`name`,`name1`,`name2`,`registered`,`globalParentId`,`status`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`) VALUES (190,'50828','JAS Worldwide Management Inc. (Atlanta)','JAS Worldwide Management Inc.','(Atlanta)',1,NULL,'Active','2017-08-18 12:00:00','Admin','2017-08-18 12:00:00','Admin');
INSERT INTO `Address` (`Id`,`NetworkParticipantId`,`type`,`street1`,`street2`,`street3`,`city`,`subdivision`,`country`,`latitude`,`longitude`,`geoLocationId`,`url`,`lastModifiedDate`,`lastModifiedBy`) VALUES (NULL,190,'Primary','Shannonweg 11','Noord-Holland','1118LA','Schiphol',NULL,'Netherlands',NULL,NULL,'NLSPL',NULL,'2017-08-22 00:00:00','Admin');
INSERT INTO `NetworkFunction` (`NetworkParticipantId`,`functionCode`,`active`,`lastModifiedDate`,`lastModifiedBy`) VALUES (190,'Forwarder',1,'2017-08-18 12:00:00','Admin');
INSERT INTO `Identifier` (`NetworkParticipantId`,`type`,`effectiveFrom`,`effectiveUntil`,`value`,`lastModifiedDate`,`lastModifiedBy`) VALUES (190,'inttraCompanyId','2017-01-01 12:00:00',NULL,'834286','2017-08-18 12:00:00','Admin');
