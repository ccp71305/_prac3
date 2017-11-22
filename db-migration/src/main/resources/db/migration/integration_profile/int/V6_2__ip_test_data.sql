-- Integration Profile Format Attributes for FA details for existing Integration Profile Format for CA2000 (NP 199, IPF 2)

INSERT INTO `IntegrationProfileFormatAttribute` (`Id`,`integrationProfileFormatId`,`integrationProfileFormatAttrTypeCode`,`value`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`)
VALUES (18,2,'faRequested','True','2017-11-22 00:00:00','Admin','2017-11-22 00:00:00','Admin');

INSERT INTO `IntegrationProfileFormatAttribute` (`Id`,`integrationProfileFormatId`,`integrationProfileFormatAttrTypeCode`,`value`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`)
VALUES (19,2,'faIntegrationProfileFormatId','5','2017-11-22 00:00:00','Admin','2017-11-22 00:00:00','Admin');

-- New Integration Profile Format for the IFTSTA FA for CA2000 (IP 2, NP 199)

INSERT INTO `IntegrationProfileFormat` (`Id`,`integrationProfileId`,`formatId`,`transformerName`,`active`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`)
VALUES (5,2,121,'CONTRL_D99B_OUT_V1',1,'2017-11-22 00:00:00','Admin','2017-11-22 00:00:00','Admin');

-- Integration Profile Format Attributes for the new IPF for CA2000 (IPF 5, IP 2, NP 199)

INSERT INTO `IntegrationProfileFormatAttribute` (`Id`,`integrationProfileFormatId`,`integrationProfileFormatAttrTypeCode`,`value`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`)
VALUES (20,5,'fileArchivePath','[mftId]/outbound_archive/CONTRL/[YYYYMMDD]/','2017-11-22 00:00:00','Admin','2017-11-22 00:00:00','Admin');

INSERT INTO `IntegrationProfileFormatAttribute` (`Id`,`integrationProfileFormatId`,`integrationProfileFormatAttrTypeCode`,`value`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`)
VALUES (21,5,'fileDeliveryPath','[mftId]/outbound/[format]/','2017-11-22 00:00:00','Admin','2017-11-22 00:00:00','Admin');

INSERT INTO `IntegrationProfileFormatAttribute` (`Id`,`integrationProfileFormatId`,`integrationProfileFormatAttrTypeCode`,`value`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`)
VALUES (22,5,'fileNamePattern','[format]_[gmtDateTime]_[randomSequence] ','2017-11-22 00:00:00','Admin','2017-11-22 00:00:00','Admin');

INSERT INTO `IntegrationProfileFormatAttribute` (`Id`,`integrationProfileFormatId`,`integrationProfileFormatAttrTypeCode`,`value`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`)
VALUES (23,5,'fileNameSuffix','txt','2017-11-22 00:00:00','Admin','2017-11-22 00:00:00','Admin');

--- Following IPF Attributes are not needed for FA as these details are taken from the IB message.  Listed for reference.

-- INSERT INTO `IntegrationProfileFormatAttribute` (`Id`,`integrationProfileFormatId`,`integrationProfileFormatAttrTypeCode`,`value`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`)
--VALUES (24,5,'senderEDIId','INTTRA','2017-11-22 00:00:00','Admin','2017-11-22 00:00:00','Admin');

-- INSERT INTO `IntegrationProfileFormatAttribute` (`Id`,`integrationProfileFormatId`,`integrationProfileFormatAttrTypeCode`,`value`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`)
--VALUES (25,5,'receiverEDIId','CA2000','2017-11-22 00:00:00','Admin','2017-11-22 00:00:00','Admin');

-- INSERT INTO `IntegrationProfileFormatAttribute` (`Id`,`integrationProfileFormatId`,`integrationProfileFormatAttrTypeCode`,`value`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`)
--VALUES (26,5,'groupReceiverEDIId','CA2000','2017-11-22 00:00:00','Admin','2017-11-22 00:00:00','Admin');

-- INSERT INTO `IntegrationProfileFormatAttribute` (`Id`,`integrationProfileFormatId`,`integrationProfileFormatAttrTypeCode`,`value`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`)
--VALUES (27,5,'groupSenderEDIId','INTTRA','2017-11-22 00:00:00','Admin','2017-11-22 00:00:00','Admin');