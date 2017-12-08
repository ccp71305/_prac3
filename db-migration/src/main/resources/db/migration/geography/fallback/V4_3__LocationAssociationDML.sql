-- CNANJ, Anji, Zhejiang Location and Code used only by HL in schedules.  Neither Location nor Code found in UN ECE.

insert into Location
(Id,countryReferenceId,subdivisionReferenceId,standardName,latitude,longitude,statusCode,statusDate,statusBy,createdDate,createdBy,lastModifiedDate,lastModifiedBy)
values (400000,1890,664,'Anji',NULL,NULL,'active','2017-09-15 12:00:00','admin','2017-09-25 12:00:00','admin','2017-09-25 12:00:00','admin');

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (400000,null,'UNLOCODE','CNANJ','1970-01-01 00:00:00',null,'2017-09-25 12:00:00','admin','2017-09-25 12:00:00','admin');

INSERT INTO LocationFunction
(locationReferenceId,Id,functionCode,createdDate,createdBy,lastModifiedDate,lastModifiedBy,active)
VALUES (400000,null,'port','2017-09-25 12:00:00','admin','2017-09-25 12:00:00','admin',1);

-- - 312826, NOAKO  UN ECE Added 1701

insert into Location
(Id,countryReferenceId,subdivisionReferenceId,standardName,latitude,longitude,statusCode,statusDate,statusBy,createdDate,createdBy,lastModifiedDate,lastModifiedBy)
values (312826,2009,3112,'Aurskog',NULL,NULL,'active','2017-09-25 12:00:00','admin','2017-09-25 12:00:00','admin','2017-09-25 12:00:00','admin');

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (312826,null,'UNLOCODE','NOAKO','2017-01-01 00:00:00',null,'2017-09-25 12:00:00','admin','2017-09-25 12:00:00','admin');

INSERT INTO LocationFunction
(locationReferenceId,Id,functionCode,createdDate,createdBy,lastModifiedDate,lastModifiedBy,active)
VALUES (312826,null,'roadTerminal','2017-09-25 12:00:00','admin','2017-09-25 12:00:00','admin',1);

-- 312827, RUBNK UN ECE Added 1701

insert into Location
(Id,countryReferenceId,subdivisionReferenceId,standardName,latitude,longitude,statusCode,statusDate,statusBy,createdDate,createdBy,lastModifiedDate,lastModifiedBy)
values (312827,2033,3568,'Bronka Port ',NULL,NULL,'active','2017-09-25 12:00:00','admin','2017-09-25 12:00:00','admin','2017-09-25 12:00:00','admin');

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (312827,null,'UNLOCODE','RUBNK','2017-01-01 00:00:00',null,'2017-09-25 12:00:00','admin','2017-09-25 12:00:00','admin');

INSERT INTO LocationFunction
(locationReferenceId,Id,functionCode,createdDate,createdBy,lastModifiedDate,lastModifiedBy,active)
VALUES (312827,null,'roadTerminal','2017-09-25 12:00:00','admin','2017-09-25 12:00:00','admin',1);


INSERT INTO LocationFunction
(locationReferenceId,Id,functionCode,createdDate,createdBy,lastModifiedDate,lastModifiedBy,active)
VALUES (312827,null,'railTerminal','2017-09-25 12:00:00','admin','2017-09-25 12:00:00','admin',1);


INSERT INTO LocationFunction
(locationReferenceId,Id,functionCode,createdDate,createdBy,lastModifiedDate,lastModifiedBy,active)
VALUES (312827,null,'port','2017-09-25 12:00:00','admin','2017-09-25 12:00:00','admin',1);

-- -------------------------- Guangzhou

-- Guangzhou (CNGGZ)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221405,null,'UNLOCODE','CNCAN','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221405,null,'UNLOCODE','CNGZG',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- Guangzhou Baiyun International Apt (CNCAN)

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221406,null,'UNLOCODE','CNGGZ',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221406,null,'UNLOCODE','CNGZG',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- Guangzhou Pt (CNGZG)

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221407,null,'UNLOCODE','CNGGZ',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221407,null,'UNLOCODE','CNCAN',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');


-- -------------------------- Zhengzhou

-- Zhengzhou (CNZGZ)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222611,null,'UNLOCODE','CNCGO','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222611,null,'UNLOCODE','CNZZZ',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- Zhengzhou Xinzheng International Apt (CNCGO)

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222612,null,'UNLOCODE','CNZGZ',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222612,null,'UNLOCODE','CNZZZ',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- Zhengzhoudong Railway Station (CNZZZ)

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222613,null,'UNLOCODE','CNZGZ',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222613,null,'UNLOCODE','CNCGO',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- -------------------------- Chongqing

-- Chongqing (CNCQI) 221177

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221177,null,'UNLOCODE','CNCKG','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221177,null,'UNLOCODE','CNCHQ',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- Chongqing Pt (CNCHQ) 221179

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221179,null,'UNLOCODE','CNCKG',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221179,null,'UNLOCODE','CNCQI',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- Chongqing Jiangbei International Apt (CNCKG) 221178

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221178,null,'UNLOCODE','CNCHQ',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221178,null,'UNLOCODE','CNCQI',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- -------------------------- Dalian

-- Dalian (CNDAL)  221212

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221212,null,'UNLOCODE','CNDLC','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221212,null,'UNLOCODE','CNDAG',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- Dalian Pt (CNDAG)  221213

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221213,null,'UNLOCODE','CNDLC',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221213,null,'UNLOCODE','CNDAL',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- Dalian Zhoushuizi International Apt (CNDLC)  221214

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221214,null,'UNLOCODE','CNDAG',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221214,null,'UNLOCODE','CNDAL',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');


-- -------------------------- Fuzhou

-- Fuzhou (CNFZH)  221353

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221353,null,'UNLOCODE','CNFOC','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221353,null,'UNLOCODE','CNFZG',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- Fuzhou Changle International Apt (CNFOC)  221354

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221354,null,'UNLOCODE','CNFZG',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221354,null,'UNLOCODE','CNFZH',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- Fuzhou Pt (CNFZG)  221355

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221355,null,'UNLOCODE','CNFZH',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221355,null,'UNLOCODE','CNFOC',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- -------------------------- Foshan

-- Foshan New Pt (CNFRT)  221330

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221330,null,'UNLOCODE','CNFOS','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221330,null,'UNLOCODE','CNFUO',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- Foshan Apt (CNFUO)  221329

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221329,null,'UNLOCODE','CNFRT',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221329,null,'UNLOCODE','CNFOS',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- Foshan Railway Station (CNFOS)  221331

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221331,null,'UNLOCODE','CNFRT',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221331,null,'UNLOCODE','CNFUO',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- -------------------------- Haikou

-- Haikou (CNHKO)  221438

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221438,null,'UNLOCODE','CNHAK','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221438,null,'UNLOCODE','CNHXG',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221438,null,'UNLOCODE','CNHIG',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');


-- Haikou Meilan International Apt (CNHAK)  221439

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221439,null,'UNLOCODE','CNHIG',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221439,null,'UNLOCODE','CNHXG',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221439,null,'UNLOCODE','CNHKO',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- Haikou New Pt (CNHXG)  221440

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221440,null,'UNLOCODE','CNHKO',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221440,null,'UNLOCODE','CNHAK',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221440,null,'UNLOCODE','CNHIG',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- Haikou Pt (CNHIG)  221441

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221441,null,'UNLOCODE','CNHXG',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221441,null,'UNLOCODE','CNHAK',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221441,null,'UNLOCODE','CNHKO',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- --------------------------- Ningbo

-- Ningbo (CNNBO)  221929

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221929,null,'UNLOCODE','CNNGB','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221929,null,'UNLOCODE','CNNBG',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');


-- Ningbo Lishe International Apt (CNNGB)  221930

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221930,null,'UNLOCODE','CNNBG',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221930,null,'UNLOCODE','CNNBO',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- Ningbo Pt (CNNBG)  221931

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221931,null,'UNLOCODE','CNNBO',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221931,null,'UNLOCODE','CNNGB',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- ---------- Lines 1 - 341 Published on 09/22 -----------------------------------------------------------------

-- --------------------------- Nanjing

-- Nanjing (CNNJI)  221897

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221897,null,'UNLOCODE','CNNKG','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221897,null,'UNLOCODE','CNNJG',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- Nanjing Lukou International Apt (CNNKG)  221898

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221898,null,'UNLOCODE','CNNJG',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221898,null,'UNLOCODE','CNNJI',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- Nanjing Pt (CNNJG)  221899

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221899,null,'UNLOCODE','CNNKG',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221899,null,'UNLOCODE','CNNJI',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- --------------------------- Shanghai

-- Shanghai (CNSGH)  222100

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222100,null,'UNLOCODE','CNSHA','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222100,null,'UNLOCODE','CNSHG',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- Shanghai Hongqiao International Apt (CNSHA)  222101

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222101,null,'UNLOCODE','CNSHG',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222101,null,'UNLOCODE','CNSGH',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- Shanghai Pt (CNSHG)  222102

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222102,null,'UNLOCODE','CNSGH',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222102,null,'UNLOCODE','CNSHA',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- --------------------------- Shenzhen

-- Shenzhen (CNSNZ)  222143

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222143,null,'UNLOCODE','CNSZX','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222143,null,'UNLOCODE','CNSZP',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- Shenzhen Baoan International Apt (CNSZX)  222144

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222144,null,'UNLOCODE','CNSZP',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222144,null,'UNLOCODE','CNSNZ',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- Shenzhen Pt (CNSZP)  222145

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222145,null,'UNLOCODE','CNSZX',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222145,null,'UNLOCODE','CNSNZ',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- - Resume

-- --------------------------- Qingdao

-- Qingdao (CNQIN)  221998

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221998,null,'UNLOCODE','CNTAO','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221998,null,'UNLOCODE','CNQDG',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- Qingdao Liuting International Apt (CNTAO)  221999

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221999,null,'UNLOCODE','CNQDG',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221999,null,'UNLOCODE','CNQIN',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- Qingdao Pt (CNQDG)  222000

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222000,null,'UNLOCODE','CNTAO',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222000,null,'UNLOCODE','CNQIN',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');


-- --------------------------- Tianjin

-- Tianjin (CNTNJ)  222263

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222263,null,'UNLOCODE','CNTSN','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222263,null,'UNLOCODE','CNTNG',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- Tianjin Binhai International Apt (CNTSN)  222264

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222264,null,'UNLOCODE','CNTNG',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222264,null,'UNLOCODE','CNTNJ',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- Tianjin Pt (CNTNG)  222265

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222265,null,'UNLOCODE','CNTNJ',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222265,null,'UNLOCODE','CNTSN',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- --------------------------- Wuhan

-- Wuhan (CNNHN)  222338

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222338,null,'UNLOCODE','CNWUH','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222338,null,'UNLOCODE','CNWHG',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');


-- Wuhan Pt (CNWHG)  222339

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222339,null,'UNLOCODE','CNWUH',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222339,null,'UNLOCODE','CNNHN',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- Wuhan Tianhe International Apt (CNWUH) 222340

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222340,null,'UNLOCODE','CNNHN',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222340,null,'UNLOCODE','CNWHG',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');


-- --------------------------- Xiamen

-- Xiamen (CNXAM)  222370

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222370,null,'UNLOCODE','CNXMN','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222370,null,'UNLOCODE','CNXMH',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222370,null,'UNLOCODE','CNXMG',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- Xiamen Gaoqi International Apt (CNXMN)    222371

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222371,null,'UNLOCODE','CNXAM',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222371,null,'UNLOCODE','CNXMG',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222371,null,'UNLOCODE','CNXMH',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- Xiamen Haicang (CNXMH)  222372

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222372,null,'UNLOCODE','CNXAM',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222372,null,'UNLOCODE','CNXMG',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222372,null,'UNLOCODE','CNXMN',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- Xiamen Pt (CNXMG)  222373

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222373,null,'UNLOCODE','CNXMN',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222373,null,'UNLOCODE','CNXAM',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');


insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222373,null,'UNLOCODE','CNXMH',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');


-- --------------------------- Yantai

-- Yantai (CNYAT)  222513

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222513,null,'UNLOCODE','CNYNT','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222513,null,'UNLOCODE','CNYTG',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- Yantai Laishan International Apt (CNYNT)  222514

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222514,null,'UNLOCODE','CNYTG',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222514,null,'UNLOCODE','CNYAT',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- Yantai Pt (CNYTG)  222515

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222515,null,'UNLOCODE','CNYAT',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222515,null,'UNLOCODE','CNYNT',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- 213217	Al Manamah	BHAMH

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (213217,null,'UNLOCODE','BHMAN','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- 221129, Changde CNCDE (CNCGD)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221129,null,'UNLOCODE','CNCDE','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- 221145, Changshu CNCGU (CNCGS)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221145,null,'UNLOCODE','CNCGU','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- 221138, Changping  CNCPG (CNCPI)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221138,null,'UNLOCODE','CNCPG','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- 221318, Fangcun  CNFGN (CNFCN)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221318,null,'UNLOCODE','CNFGN','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- 221338, FUQING  CNFUG (CNFQG)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221338,null,'UNLOCODE','CNFUG', '1970-01-01 00:00:00',null, '2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- 221372, Gaosha CNGAS (CNGSH)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221372,null,'UNLOCODE','CNGAS','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- 221385, Gongyi  CNGGY (CNTSG)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221385,null,'UNLOCODE','CNGGY','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- 221442, Haimen, Guangdong  CNHME (CNCYH) Province in Legacy is 33, Zhejiang

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221442,null,'UNLOCODE','CNHME','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- 221536, Huangpu Pt  CNHOP (CNHUA)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221536,null,'UNLOCODE','CNHOP','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

--  221172,  Chifeng  (CNCFS)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221172,null,'UNLOCODE','CNCHI','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

--  221175,  Chizhou Pt (CNCHI)  Schedules are correctly associated with CNCHI in Legacy, but the Legacy City_Name, Chifeng, is incorrect.

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221175,null,'UNLOCODE','CNCFS','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- 221204  Defang PT (CNDFG)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221204,null,'UNLOCODE','CNDFE','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');
--  Schedules are associated with CNDFG in Legacy, but the Legacy City Name, Dongfeng is incorrect.  The correct code for Dongfeng is associated.

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221204,null,'UNLOCODE','CNDFN',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- 221572 Jian (CNJIN)

-- Legacy definitions for CNJAN and CNJIN are incorrect.  It looks as though Yang Ming is using CNJAN for Jian,
-- but it now refers to Jiangan Railway station in a different province.

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221572,null,'UNLOCODE','CNJAN','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- 221703, Lanshi (CNLSI)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221703,null,'UNLOCODE','CNLAN','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');


-- - 221831,  Mafang (CNSHM)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221831,null,'UNLOCODE','CNMFG','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- 222080, Sanshan Pt (CNNHS) -- (Expired - Sanshan(Nanhai) - CNSSH)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222080,null,'UNLOCODE','CNSSH','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

--  222112 Shantou Pt (CNSTG)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222112,null,'UNLOCODE','CNSWA','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- 221617 Jieyang Chaoshan Airport

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221617,null,'UNLOCODE','CNSTG',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

--  222230 Taicang PT (CNTAC)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222230,null,'UNLOCODE','CNTAG','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

--  222308, Waihai (CNWIH)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222308,null,'UNLOCODE','CNWAI','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- 222401	Xiaolan (CNXAO)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222401,null,'UNLOCODE','CNXIL','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- 222431,  Xingang (CNXGA)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222431,null,'UNLOCODE','CNXIG','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- 222415,  Xigaze (CNXIG)

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222415,null,'UNLOCODE','CNXGA',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- 222210, Songzikou (CNSZK)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222210,null,'UNLOCODE','CNYBE','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- 221077,	Beijiao (CNBIJ)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (221077,null,'UNLOCODE','CNYQS','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

--  222607,	Zhapu Pt (CNZPU)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (222607,null,'UNLOCODE','CNZAP','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

--  229689,	Kaiserslautern (DEKLT)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (229689,null,'UNLOCODE','DEVGH','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

--  235968	As Suways (Suez) (EGSUZ)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (235968,null,'UNLOCODE','EGSZC','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

--  241901	Aulnoye-Aymeries (FRAUL)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (241901,null,'UNLOCODE','FRAYX','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- 250095, 	Orly	(FRYLR)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (250095,null,'UNLOCODE','FRORY','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- 250096	Orly International Airport	(FRORY)

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (250096,null,'UNLOCODE','FRYLR',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- 259180, 	Pinxton	(GBXPI)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (259180,null,'UNLOCODE','GBPIX','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- 261129, 	Saint Barthelemy	(GPSBH)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (261129,null,'UNLOCODE','GPGUS','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

--  261477,	Korinthos	(GRKRT)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (261477,null,'UNLOCODE','GRCRG','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- 273717,	Satsumasendai	(JPSEN)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (273717,null,'UNLOCODE','JPSTS','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- 277510,	Tanjung Manis	(MYTMP)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (277510,null,'UNLOCODE','MYTMI','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

--  279812,	Bergen	(NOBGO)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (279812,null,'UNLOCODE','NONTN','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

--  280679	Straume	(NOUME)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (280679,null,'UNLOCODE','NOSTM','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

--  280747	Trondheim	NOTRD

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (280747,null,'UNLOCODE','NOTIL','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

--  285710,	Branesti	(ROBTS)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (285710,null,'UNLOCODE','ROBST','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- 287229,	Ad Dammam	(SADMM)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (287229,null,'UNLOCODE','SADFZ','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- 289167,	Humenne	(SKHNE)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (289167,null,'UNLOCODE','SKHUM','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- 296836,	Eliot, ME	(USEL9)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (296836,null,'UNLOCODE','USEL1','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- 303460	Mosel, WI	(USM9S)  - Invalid City Name in Legacy, linked to Eliot, ME (above)

insert into LocationIdentifierAssociation
(locationReferenceId, Id, type, value, active, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (303460,null,'UNLOCODE','USEL9',1,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- 306241,	Rancho Cucamonga, CA	(USRCU)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (306241,null,'UNLOCODE','USKKG','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

--  300512	Kaufman, TX	USKFA

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (300512,null,'UNLOCODE','USKUF','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

-- 305926,	Port Washington, NY	(USPOW)

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (305926,null,'UNLOCODE','USRWR','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

--  310789	Wilkes-Barre, PA	USWBE

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (310789,null,'UNLOCODE','USWKB','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');

--  311849	Tan Cang	VNTCG

insert into LocationIdentifier
(locationReferenceId, Id, type, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate,lastModifiedBy)
values (311849,null,'UNLOCODE','VNTCT','1970-01-01 00:00:00',null,'2017-09-15 12:00:00','admin','2017-09-15 12:00:00','admin');
