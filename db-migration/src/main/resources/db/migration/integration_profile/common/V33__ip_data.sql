-- Format.id = 73
update Network.Format set envelopeVersion = '005030', archiveFormatType = '300_IFTMBF' where Id = 73;

update Network.Format set envelopeCode = 'X12' where Id = 13;


INSERT INTO `Format`
(`id`, `code`,`format`,`directionCode`,`envelopeCode`,
`contextCode`,`description`,`inttraVersion`,
`envelopeVersion`,`grouped`,`active`,`createdDate`,
`createdBy`,`lastModifiedDate`,`lastModifiedBy`,`archiveFormatType`)
VALUES
(139, 'I_BK_300_4010_V_2_0','300','inbound','X12',
'requestBooking','3002_4010_IN','2','004010',0,1,
'2020-12-21 00:00:00.000','Admin','2020-12-21 00:00:00.000',NULL,'300_IFTMBF');


INSERT INTO `Format`
(`id`, `code`,`format`,`directionCode`,`envelopeCode`,
`contextCode`,`description`,`inttraVersion`,
`envelopeVersion`,`grouped`,`active`,`createdDate`,
`createdBy`,`lastModifiedDate`,`lastModifiedBy`,`archiveFormatType`)
VALUES
(140, 'O_BK_301_4010_V_2_0','301','outbound','X12',
'confirmBooking','3012_4010_OUT','2','4010',0,1,
'2020-12-20 00:00:00.000','Admin','2020-12-21 00:00:00.000',NULL,NULL);

