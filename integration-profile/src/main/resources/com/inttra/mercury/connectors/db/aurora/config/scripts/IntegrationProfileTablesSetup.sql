USE Network;

INSERT INTO `Network`.`NetworkParticipant`
(Id, type, globalId, name, name1, name2, status, statusDate, statusBy,
                               createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES
  ('0d1fef1f-fd9e-4cbb-a7e6-e7afe9efdf63', 'Type 1', 'Globe Theater',
    'Name', 'Name 1', 'Name 2', 'Status', '1967-12-29 05:00:00', NULL,
      '2017-12-29 05:00:00', 'Created By', '2027-12-29 05:00:00', 'Modified By');

INSERT INTO `Network`.`Module`
(`code`, `description`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`)
VALUES
  ('moduleCode','moduleCode',null,null,null,null);

INSERT INTO `Network`.`Context`
(`code`, `moduleCode`, `description`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`)
VALUES
  ('contextCode','moduleCode','description',null,null,null,null);

INSERT INTO `Network`.`Format`
(`Id`, `code`, `format`, `directionCode`, `envelopeCode`, `contextCode`, `description`, `inttraVersion`,
 `envelopeVersion`, `grouped`, `active`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`)
VALUES
  (null,'formatSampleCode','formatSample','Inbound','XML',
    'contextCode','desctiption','iv','ev',
    true,true,null,null,null,null);

INSERT INTO `IntegrationProtocol` (`code`,`transportCode`,`description`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`)
VALUES
  ('APIOauth','SMS','',NULL,NULL,NULL,NULL),
  ('APISimple','HTTP','',NULL,NULL,NULL,NULL),
  ('MFT_AS2','Email','',NULL,NULL,NULL,NULL),
  ('MFT_FTP','HTTP','',NULL,NULL,NULL,NULL);

INSERT INTO `Network`.`IntegrationProfileAttributeType`
(`code`, `integrationProtocolCode`, `description`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`)
VALUES ('FTP_ID',"APISimple","Test Profile Attr",null,null,null,null),
('mftIf',"APISimple","Test Profile Attr",null,null,null,null),
('ediId',"APISimple","Test Profile Attr",null,null,null,null);

INSERT INTO `Network`.`IntegrationProfileFormatAttrType`
(`code`, `envelopeCode`, `description`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`)
VALUES
  ('FTP_ID','XML','blah',null,null,null,null),
  ('mftId','XML','blah',null,null,null,null),
  ('ediId','XML','blah',null,null,null,null);

INSERT INTO `Network`.`IntegrationProfile`
(`Id`, `networkParticipantId`, `name`, `integrationProtocolCode`, `status`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`)
VALUES
  (null,'0d1fef1f-fd9e-4cbb-a7e6-e7afe9efdf63','sample','APISimple','Active',null,null,null,null);