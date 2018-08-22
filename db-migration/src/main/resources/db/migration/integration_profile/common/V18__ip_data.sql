INSERT INTO `Context` (`code`,`moduleCode`,`description`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`) 
VALUES ('publishRate','Rates',NULL,'2018-08-16 12:00:00','Admin','2018-08-16 12:00:00','Admin');

insert  into `Format`(`Id`,`code`,`format`,`directionCode`,`envelopeCode`,`contextCode`,`description`,`inttraVersion`,
`envelopeVersion`,`grouped`,`active`,
`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`, `archiveFormatType`) values 
(128,'RATES','RATES','inbound',
'CSV','publishRate','Rates','1','1',0,1,
'2018-08-16 12:00:00','Admin','2018-08-16 12:00:00','Admin', 'Rates_v1');
