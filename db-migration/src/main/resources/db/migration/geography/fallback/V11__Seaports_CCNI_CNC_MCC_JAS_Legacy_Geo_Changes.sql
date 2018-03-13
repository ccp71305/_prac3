-- New Seaports for CCNI, CNC, MCC

INSERT INTO `LocationFunction` (`locationReferenceId`, `functionCode`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`, `active`) Values (235515, 'seaport', '2018-01-24 12:00:00', 'admin', '2018-01-12 12:00:00', 'admin', NULL);
INSERT INTO `LocationFunction` (`locationReferenceId`, `functionCode`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`, `active`) Values (263603, 'seaport', '2018-01-24 12:00:00', 'admin', '2018-01-12 12:00:00', 'admin', NULL);
INSERT INTO `LocationFunction` (`locationReferenceId`, `functionCode`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`, `active`) Values (263776, 'seaport', '2018-01-24 12:00:00', 'admin', '2018-01-12 12:00:00', 'admin', NULL);
INSERT INTO `LocationFunction` (`locationReferenceId`, `functionCode`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`, `active`) Values (274621, 'seaport', '2018-01-24 12:00:00', 'admin', '2018-01-12 12:00:00', 'admin', NULL);
INSERT INTO `LocationFunction` (`locationReferenceId`, `functionCode`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`, `active`) Values (277435, 'seaport', '2018-01-24 12:00:00', 'admin', '2018-01-12 12:00:00', 'admin', NULL);
INSERT INTO `LocationFunction` (`locationReferenceId`, `functionCode`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`, `active`) Values (277515, 'seaport', '2018-01-24 12:00:00', 'admin', '2018-01-12 12:00:00', 'admin', NULL);
INSERT INTO `LocationFunction` (`locationReferenceId`, `functionCode`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`, `active`) Values (286499, 'seaport', '2018-01-24 12:00:00', 'admin', '2018-01-12 12:00:00', 'admin', NULL);
INSERT INTO `LocationFunction` (`locationReferenceId`, `functionCode`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`, `active`) Values (286529, 'seaport', '2018-01-24 12:00:00', 'admin', '2018-01-12 12:00:00', 'admin', NULL);

-- New Seaports per JAS Request (3/13/2018)

INSERT INTO `LocationFunction` (`locationReferenceId`, `functionCode`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`, `active`) Values (221911, 'seaport', '2018-03-13 12:00:00', 'admin', '2018-03-13 12:00:00', 'admin', NULL);
INSERT INTO `LocationFunction` (`locationReferenceId`, `functionCode`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`, `active`) Values (263453, 'seaport', '2018-03-13 12:00:00', 'admin', '2018-03-13 12:00:00', 'admin', NULL);
INSERT INTO `LocationFunction` (`locationReferenceId`, `functionCode`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`, `active`) Values (265267, 'seaport', '2018-03-13 12:00:00', 'admin', '2018-03-13 12:00:00', 'admin', NULL);
INSERT INTO `LocationFunction` (`locationReferenceId`, `functionCode`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`, `active`) Values (265932, 'seaport', '2018-03-13 12:00:00', 'admin', '2018-03-13 12:00:00', 'admin', NULL);

-- New Location Identifier Association for Batam, Indonesia per JAS Request (3/13/2018)

INSERT into `LocationIdentifierAssociation` (`locationReferenceId`, `Id`, `type`, `value`, `active`, `createdDate`, `createdBy`, `lastModifiedDate`,`lastModifiedBy`) Values (263452,null,'UNLOCODE','IDBTM',1,'2018-03-13 12:00:00','admin','2018-03-13 12:00:00','admin');
INSERT into `LocationIdentifierAssociation` (`locationReferenceId`, `Id`, `type`, `value`, `active`, `createdDate`, `createdBy`, `lastModifiedDate`,`lastModifiedBy`) Values (263453,null,'UNLOCODE','IDBTH',1,'2018-03-13 12:00:00','admin','2018-03-13 12:00:00','admin');

-- March GEO Changes (Resulting from Legacy Announcement, 3/9/2018)

-- Rio de Janiero (BRRIO, 215148)

INSERT into `LocationIdentifier` (`locationReferenceId`, `Id`, `type`, `value`, `effectiveFrom`, `effectiveUntil`, `createdDate`, `createdBy`, `lastModifiedDate`,`lastModifiedBy`) Values (215148,null,'UNLOCODE','BRRJO','1970-01-01 00:00:00',null,'2018-03-13 12:00:00','admin','2018-03-13 12:00:00','admin');

-- Vila do Conde Pt/Barcarena (BRVIC, 215691)

UPDATE `Location` set `standardName` = "Vila do Conde Pt/Barcarena" where `Id` = 215691;
INSERT into `LocationIdentifier` (`locationReferenceId`, `Id`, `type`, `value`, `effectiveFrom`, `effectiveUntil`, `createdDate`, `createdBy`, `lastModifiedDate`,`lastModifiedBy`) values (215691,null,'UNLOCODE','BRVDC','2018-01-01 00:00:00',null,'2018-03-13 12:00:00','admin','2018-03-13 12:00:00','admin');
UPDATE `LocationIdentifier` set `EffectiveFrom` = '1970-01-01 00:00:00', `lastModifiedDate` = '2018-03-13 12:00:00' where `locationReferenceId` = 215691 and `value` = 'BRVIC';

-- Vitoria da Conquista	(BRVDC, 215709)

UPDATE `LocationIdentifier` set `EffectiveFrom` = '2018-01-01 00:00:00', `value` = 'BRVCA', `lastModifiedDate` = '2018-03-13 12:00:00' where `locationReferenceId` = 215709 and `value` = 'BRVDC';

-- Vacaria (BRVCA, 215652)

UPDATE `LocationIdentifier` set `EffectiveFrom` = '2018-01-01 00:00:00',`value` = 'BRVAC',`lastModifiedDate` = '2018-03-13 12:00:00' where `locationReferenceId` = 215652 and `value` = 'BRVCA';

-- Carrollton (USCAX, 294249)

INSERT into `LocationIdentifier`(`locationReferenceId`, `Id`, `type`, `value`, `effectiveFrom`, `effectiveUntil`, `createdDate`, `createdBy`, `lastModifiedDate`,`lastModifiedBy`) values (294249,null,'UNLOCODE','USZXC','1970-01-01 00:00:00',null,'2018-03-13 12:00:00','admin','2018-03-13 12:00:00','admin');

--  Pago Pago (ASPPG,207070)

INSERT into `LocationIdentifier` (`locationReferenceId`, `Id`, `type`, `value`, `effectiveFrom`, `effectiveUntil`, `createdDate`, `createdBy`, `lastModifiedDate`,`lastModifiedBy`) values (207070,null,'UNLOCODE','USP9P','1970-01-01 00:00:00',null,'2018-03-13 12:00:00','admin','2018-03-13 12:00:00','admin');
