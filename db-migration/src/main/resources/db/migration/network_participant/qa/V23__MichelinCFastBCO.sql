-- Manufacture Francaise des Pneumatiques MICHELIN  (HQ)

INSERT INTO NetworkParticipant (Id, globalId, name, name1, name2, registered, headquarter, globalParentId, status, createdDate, createdBy, lastModifiedDate, lastModifiedBy) 
VALUES(null,"50440","Manufacture Francaise des Pneumatiques MICHELIN","Manufacture Francaise","des Pneumatiques MICHELIN",1,0,null,"Active","2002-03-06 15:53:30","Admin","2018-03-15 12:00:00","Admin");

INSERT INTO Identifier (NetworkParticipantId, type, effectiveFrom, effectiveUntil, value, lastModifiedDate, lastModifiedBy) 
VALUES ((select Id from NetworkParticipant where name = "Manufacture Francaise des Pneumatiques MICHELIN" and globalId = 50440 and createdDate = "2002-03-06 15:53:30"),"inttraCompanyId", "2018-01-01 00:00:01",null,804901,"2018-03-15 12:00:00","Admin");

INSERT INTO Address (Id, NetworkParticipantId, type, street1, street2, street3, postalCode, city, subdivision, country, latitude, longitude, geoLocationId, url, lastModifiedDate, lastModifiedBy) 
VALUES(null,(select Id from NetworkParticipant where name = "Manufacture Francaise des Pneumatiques MICHELIN" and globalId = 50440 and createdDate = "2002-03-06 15:53:30"),"Primary","23,Place des Carmes",null,null,"63040","Clermont Ferrand Cedex 9","Auvergne","France",null,null,null,null,"2018-03-15 12:00:00","Admin");

INSERT INTO `NetworkFunction` (`networkParticipantId`,`functionCode`,`active`,`lastModifiedDate`,`lastModifiedBy`) 
VALUES ((select Id from NetworkParticipant where name = "Manufacture Francaise des Pneumatiques MICHELIN" and globalId = 50440 and createdDate = "2002-03-06 15:53:30"),'Shipper',1,'2018-03-15 12:00:00','Admin');

INSERT INTO ParticipantAlias (Id, ownerType, ownerId, alias, refType, refId, prime, active,  lastModifiedDate, lastModifiedBy) 
VALUES (null,'PARTICIPANT',119, 'MICHCLEFR','PARTICIPANT',(select Id from NetworkParticipant where name = "Manufacture Francaise des Pneumatiques MICHELIN" and globalId = 50440 and createdDate = "2002-03-06 15:53:30"), 1, 1,'2018-03-15 12:00:00','Admin');

INSERT INTO Entitlement (networkParticipantId, module, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt) 
VALUES ((select Id from NetworkParticipant where name = "Manufacture Francaise des Pneumatiques MICHELIN" and globalId = 50440 and createdDate = "2002-03-06 15:53:30"),"ContainerAllocationManagement", "2018-01-01 00:00:01", null, "Admin", "2018-03-15 12:00:00");

INSERT INTO Connections (globalNetworkParticipantId, sourceNetworkParticipantId, targetNetworkParticipantId, module, type, active, lastModifiedDate, lastModifiedBy)
values ((select networkParticipantId from Identifier where type="inttraCompanyId" and value = "804901"),(select networkParticipantId from Identifier where type="inttraCompanyId" and value = "804901"), 120, "ContainerAllocationManagement", "carrier",1,"2018-03-15 12:00:00","Admin");

INSERT INTO Connections (globalNetworkParticipantId, sourceNetworkParticipantId, targetNetworkParticipantId, module, type, active, lastModifiedDate, lastModifiedBy)
values ((select networkParticipantId from Identifier where type="inttraCompanyId" and value = "804901"),(select networkParticipantId from Identifier where type="inttraCompanyId" and value = "804901"), 121, "ContainerAllocationManagement", "carrier",1,"2018-03-15 12:00:00","Admin");

INSERT INTO Connections (globalNetworkParticipantId, sourceNetworkParticipantId, targetNetworkParticipantId, module, type, active, lastModifiedDate, lastModifiedBy)
values ((select networkParticipantId from Identifier where type="inttraCompanyId" and value = "804901"),(select networkParticipantId from Identifier where type="inttraCompanyId" and value = "804901"), 122, "ContainerAllocationManagement", "carrier",1,"2018-03-15 12:00:00","Admin");

INSERT INTO Connections (globalNetworkParticipantId, sourceNetworkParticipantId, targetNetworkParticipantId, module, type, active, lastModifiedDate, lastModifiedBy)
values ((select networkParticipantId from Identifier where type="inttraCompanyId" and value = "804901"),(select networkParticipantId from Identifier where type="inttraCompanyId" and value = "804901"), 123, "ContainerAllocationManagement", "carrier",1,"2018-03-15 12:00:00","Admin");

INSERT INTO Connections (globalNetworkParticipantId, sourceNetworkParticipantId, targetNetworkParticipantId, module, type, active, lastModifiedDate, lastModifiedBy)
values ((select networkParticipantId from Identifier where type="inttraCompanyId" and value = "804901"),(select networkParticipantId from Identifier where type="inttraCompanyId" and value = "804901"), 124, "ContainerAllocationManagement", "carrier",1,"2018-03-15 12:00:00","Admin");

INSERT INTO Connections (globalNetworkParticipantId, sourceNetworkParticipantId, targetNetworkParticipantId, module, type, active, lastModifiedDate, lastModifiedBy)
values ((select networkParticipantId from Identifier where type="inttraCompanyId" and value = "804901"),(select networkParticipantId from Identifier where type="inttraCompanyId" and value = "804901"), 125, "ContainerAllocationManagement", "carrier",1,"2018-03-15 12:00:00","Admin");

INSERT INTO Connections (globalNetworkParticipantId, sourceNetworkParticipantId, targetNetworkParticipantId, module, type, active, lastModifiedDate, lastModifiedBy)
values ((select networkParticipantId from Identifier where type="inttraCompanyId" and value = "804901"),(select networkParticipantId from Identifier where type="inttraCompanyId" and value = "804901"), 126, "ContainerAllocationManagement", "carrier",1,"2018-03-15 12:00:00","Admin");

-- Michelin Asia Pacific Pte Ltd

INSERT INTO NetworkParticipant (Id, globalId, name, name1, name2, registered, headquarter, globalParentId, status, createdDate, createdBy, lastModifiedDate, lastModifiedBy) 
VALUES(null,"50440","Michelin Asia Pacific Pte Ltd","Michelin Asia Pacific Pte Ltd",null,1,0,(select networkParticipantId from Identifier where type="inttraCompanyId" and value = "804901"),"Active","2002-02-26 12:31:47","Admin","2018-03-15 12:00:00","Admin");

INSERT INTO Identifier (NetworkParticipantId, type, effectiveFrom, effectiveUntil, value, lastModifiedDate, lastModifiedBy) 
VALUES ((select Id from NetworkParticipant where name = "Michelin Asia Pacific Pte Ltd" and globalId = 50440 and createdDate = "2002-02-26 12:31:47"),"inttraCompanyId", "2018-01-01 00:00:01",null,804775,"2018-03-15 12:00:00","Admin");

INSERT INTO Address (Id, NetworkParticipantId, type, street1, street2, street3, postalCode, city, subdivision, country, latitude, longitude, geoLocationId, url, lastModifiedDate, lastModifiedBy) 
VALUES(null,(select Id from NetworkParticipant where name = "Michelin Asia Pacific Pte Ltd" and globalId = 50440 and createdDate = "2002-02-26 12:31:47"),"Primary","77 Robinson Road No. 34-01 & No. 35-01","SIA Building",null,"068896","Singapore",null,"Singapore",null,null,288557,null,"2018-03-15 12:00:00","Admin");

INSERT INTO `NetworkFunction` (`networkParticipantId`,`functionCode`,`active`,`lastModifiedDate`,`lastModifiedBy`) 
VALUES ((select Id from NetworkParticipant where name = "Michelin Asia Pacific Pte Ltd" and globalId = 50440 and createdDate = "2002-02-26 12:31:47"),'Shipper',1,'2018-03-15 12:00:00','Admin');

INSERT INTO Connections (globalNetworkParticipantId, sourceNetworkParticipantId, targetNetworkParticipantId, module, type, active, lastModifiedDate, lastModifiedBy)
values ((select networkParticipantId from Identifier where type="inttraCompanyId" and value = "804901"),(select networkParticipantId from Identifier where type="inttraCompanyId" and value = "804775"), 120, "ContainerAllocationManagement", "carrier",1,"2018-03-15 12:00:00","Admin");

INSERT INTO Connections (globalNetworkParticipantId, sourceNetworkParticipantId, targetNetworkParticipantId, module, type, active, lastModifiedDate, lastModifiedBy)
values ((select networkParticipantId from Identifier where type="inttraCompanyId" and value = "804901"),(select networkParticipantId from Identifier where type="inttraCompanyId" and value = "804775"), 121, "ContainerAllocationManagement", "carrier",1,"2018-03-15 12:00:00","Admin");

INSERT INTO Connections (globalNetworkParticipantId, sourceNetworkParticipantId, targetNetworkParticipantId, module, type, active, lastModifiedDate, lastModifiedBy)
values ((select networkParticipantId from Identifier where type="inttraCompanyId" and value = "804901"),(select networkParticipantId from Identifier where type="inttraCompanyId" and value = "804775"), 122, "ContainerAllocationManagement", "carrier",1,"2018-03-15 12:00:00","Admin");

INSERT INTO Connections (globalNetworkParticipantId, sourceNetworkParticipantId, targetNetworkParticipantId, module, type, active, lastModifiedDate, lastModifiedBy)
values ((select networkParticipantId from Identifier where type="inttraCompanyId" and value = "804901"),(select networkParticipantId from Identifier where type="inttraCompanyId" and value = "804775"), 123, "ContainerAllocationManagement", "carrier",1,"2018-03-15 12:00:00","Admin");

INSERT INTO Connections (globalNetworkParticipantId, sourceNetworkParticipantId, targetNetworkParticipantId, module, type, active, lastModifiedDate, lastModifiedBy)
values ((select networkParticipantId from Identifier where type="inttraCompanyId" and value = "804901"),(select networkParticipantId from Identifier where type="inttraCompanyId" and value = "804775"), 124, "ContainerAllocationManagement", "carrier",1,"2018-03-15 12:00:00","Admin");

INSERT INTO Connections (globalNetworkParticipantId, sourceNetworkParticipantId, targetNetworkParticipantId, module, type, active, lastModifiedDate, lastModifiedBy)
values ((select networkParticipantId from Identifier where type="inttraCompanyId" and value = "804901"),(select networkParticipantId from Identifier where type="inttraCompanyId" and value = "804775"), 125, "ContainerAllocationManagement", "carrier",1,"2018-03-15 12:00:00","Admin");

INSERT INTO Connections (globalNetworkParticipantId, sourceNetworkParticipantId, targetNetworkParticipantId, module, type, active, lastModifiedDate, lastModifiedBy)
values ((select networkParticipantId from Identifier where type="inttraCompanyId" and value = "804901"),(select networkParticipantId from Identifier where type="inttraCompanyId" and value = "804775"), 126, "ContainerAllocationManagement", "carrier",1,"2018-03-15 12:00:00","Admin");

-- MICHELIN REIFENWERKE AG & CO KGAA

INSERT INTO NetworkParticipant (Id, globalId, name, name1, name2, registered, headquarter, globalParentId, status, createdDate, createdBy, lastModifiedDate, lastModifiedBy) 
VALUES(null,"50440","MICHELIN REIFENWERKE AG & CO KGAA","MICHELIN REIFENWERKE AG & CO KGAA",null,1,0,(select networkParticipantId from Identifier where type="inttraCompanyId" and value = "804901"),"Active","2002-06-18 05:33:47","Admin","2018-03-15 12:00:00","Admin");

INSERT INTO Identifier (NetworkParticipantId, type, effectiveFrom, effectiveUntil, value, lastModifiedDate, lastModifiedBy) 
VALUES ((select Id from NetworkParticipant where name = "MICHELIN REIFENWERKE AG & CO KGAA" and globalId = 50440 and createdDate = "2002-06-18 05:33:47"),"inttraCompanyId", "2018-01-01 00:00:01",null,806663,"2018-03-15 12:00:00","Admin");

INSERT INTO Address (Id, NetworkParticipantId, type, street1, street2, street3, postalCode, city, subdivision, country, latitude, longitude, geoLocationId, url, lastModifiedDate, lastModifiedBy) 
VALUES(null,(select Id from NetworkParticipant where name = "MICHELIN REIFENWERKE AG & CO KGAA" and globalId = 50440 and createdDate = "2002-06-18 05:33:47"),"Primary","Landkommissaerstrasse 3",null,null,"D-76929","LANDAU IN DER PFALZ","RHEINLAND-PFALZ","GERMANY",null,null,230195,null,"2018-03-15 12:00:00","Admin");

INSERT INTO `NetworkFunction` (`networkParticipantId`,`functionCode`,`active`,`lastModifiedDate`,`lastModifiedBy`) 
VALUES ((select Id from NetworkParticipant where name = "MICHELIN REIFENWERKE AG & CO KGAA" and globalId = 50440 and createdDate = "2002-06-18 05:33:47"),'Shipper',1,'2018-03-15 12:00:00','Admin');

INSERT INTO Connections (globalNetworkParticipantId, sourceNetworkParticipantId, targetNetworkParticipantId, module, type, active, lastModifiedDate, lastModifiedBy)
values ((select networkParticipantId from Identifier where type="inttraCompanyId" and value = "804901"),(select networkParticipantId from Identifier where type="inttraCompanyId" and value = "806663"), 120, "ContainerAllocationManagement", "carrier",1,"2018-03-15 12:00:00","Admin");

INSERT INTO Connections (globalNetworkParticipantId, sourceNetworkParticipantId, targetNetworkParticipantId, module, type, active, lastModifiedDate, lastModifiedBy)
values ((select networkParticipantId from Identifier where type="inttraCompanyId" and value = "804901"),(select networkParticipantId from Identifier where type="inttraCompanyId" and value = "806663"), 121, "ContainerAllocationManagement", "carrier",1,"2018-03-15 12:00:00","Admin");

INSERT INTO Connections (globalNetworkParticipantId, sourceNetworkParticipantId, targetNetworkParticipantId, module, type, active, lastModifiedDate, lastModifiedBy)
values ((select networkParticipantId from Identifier where type="inttraCompanyId" and value = "804901"),(select networkParticipantId from Identifier where type="inttraCompanyId" and value = "806663"), 122, "ContainerAllocationManagement", "carrier",1,"2018-03-15 12:00:00","Admin");

INSERT INTO Connections (globalNetworkParticipantId, sourceNetworkParticipantId, targetNetworkParticipantId, module, type, active, lastModifiedDate, lastModifiedBy)
values ((select networkParticipantId from Identifier where type="inttraCompanyId" and value = "804901"),(select networkParticipantId from Identifier where type="inttraCompanyId" and value = "806663"), 123, "ContainerAllocationManagement", "carrier",1,"2018-03-15 12:00:00","Admin");

INSERT INTO Connections (globalNetworkParticipantId, sourceNetworkParticipantId, targetNetworkParticipantId, module, type, active, lastModifiedDate, lastModifiedBy)
values ((select networkParticipantId from Identifier where type="inttraCompanyId" and value = "804901"),(select networkParticipantId from Identifier where type="inttraCompanyId" and value = "806663"), 124, "ContainerAllocationManagement", "carrier",1,"2018-03-15 12:00:00","Admin");

INSERT INTO Connections (globalNetworkParticipantId, sourceNetworkParticipantId, targetNetworkParticipantId, module, type, active, lastModifiedDate, lastModifiedBy)
values ((select networkParticipantId from Identifier where type="inttraCompanyId" and value = "804901"),(select networkParticipantId from Identifier where type="inttraCompanyId" and value = "806663"), 125, "ContainerAllocationManagement", "carrier",1,"2018-03-15 12:00:00","Admin");

INSERT INTO Connections (globalNetworkParticipantId, sourceNetworkParticipantId, targetNetworkParticipantId, module, type, active, lastModifiedDate, lastModifiedBy)
values ((select networkParticipantId from Identifier where type="inttraCompanyId" and value = "804901"),(select networkParticipantId from Identifier where type="inttraCompanyId" and value = "806663"), 126, "ContainerAllocationManagement", "carrier",1,"2018-03-15 12:00:00","Admin");


