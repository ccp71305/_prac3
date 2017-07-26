USE Network;

DROP TABLE IF EXISTS IntegrationProfileFormatAttribute;
DROP TABLE IF EXISTS IntegrationProfileFormat;
DROP TABLE IF EXISTS IntegrationProfileFormatAttrType;
DROP TABLE IF EXISTS IntegrationProfileAttribute;
DROP TABLE IF EXISTS IntegrationProfile;
DROP TABLE IF EXISTS IntegrationProfileAttributeType;
DROP TABLE IF EXISTS IntegrationProtocol;
DROP TABLE IF EXISTS Format;
DROP TABLE IF EXISTS Context;
DROP TABLE IF EXISTS Module;

CREATE TABLE Module (
  code             VARCHAR(70),
  description      VARCHAR(256),
  createdDate      DATETIME DEFAULT CURRENT_TIMESTAMP,
  createdBy        VARCHAR(35),
  lastModifiedDate DATETIME DEFAULT CURRENT_TIMESTAMP,
  lastModifiedBy   VARCHAR(35),
  PRIMARY KEY (code)
);

CREATE TABLE Context (
  code             VARCHAR(70),
  moduleCode       VARCHAR(70), -- is code and moduleCode 1:1??? as we are making code PK
  description      VARCHAR(256),
  createdDate      DATETIME DEFAULT CURRENT_TIMESTAMP,
  createdBy        VARCHAR(35),
  lastModifiedDate DATETIME DEFAULT CURRENT_TIMESTAMP,
  lastModifiedBy   VARCHAR(35),
  PRIMARY KEY (code),
  FOREIGN KEY (moduleCode)
  REFERENCES Module (code)
);

CREATE TABLE Format (
  Id               INT NOT NULL AUTO_INCREMENT,
  code             VARCHAR(70),
  format           VARCHAR(70),
  directionCode    VARCHAR(70) CHECK (directionCode IN (
    'Inbound',
    'Outbound',
    'Synchronous')),
  envelopeCode     VARCHAR(70) CHECK (envelopeCode IN (
    'XML',
    'EDIFACT',
    'X.12',
    'MIME',
    'FF')),
  contextCode      VARCHAR(70),
  description      VARCHAR(256),
  inttraVersion    VARCHAR(35),
  envelopeVersion  VARCHAR(35),
  grouped          BOOLEAN,
  active           BOOLEAN,
  createdDate      DATETIME DEFAULT CURRENT_TIMESTAMP,
  createdBy        VARCHAR(35),
  lastModifiedDate DATETIME DEFAULT CURRENT_TIMESTAMP,
  lastModifiedBy   VARCHAR(35),
  PRIMARY KEY (Id),
  FOREIGN KEY (contextCode)
  REFERENCES Context (code)
);

CREATE TABLE IntegrationProtocol (
  code             VARCHAR(70), -- is code and transportCode 1:1??? as we are making code PK
  transportCode    VARCHAR(70) CHECK (transportCode IN (
    'HTTP',
    'Email',
    'SMS')),
  description      VARCHAR(256),
  createdDate      DATETIME DEFAULT CURRENT_TIMESTAMP,
  createdBy        VARCHAR(35),
  lastModifiedDate DATETIME DEFAULT CURRENT_TIMESTAMP,
  lastModifiedBy   VARCHAR(35),
  PRIMARY KEY (code)
);

CREATE TABLE IntegrationProfileAttributeType (
  code                    VARCHAR(70), -- is code and integrationProtocolCode 1:1??? as we are making code PK
  integrationProtocolCode VARCHAR(70),
  description             VARCHAR(256),
  createdDate             DATETIME DEFAULT CURRENT_TIMESTAMP,
  createdBy               VARCHAR(35),
  lastModifiedDate        DATETIME DEFAULT CURRENT_TIMESTAMP,
  lastModifiedBy          VARCHAR(35),
  PRIMARY KEY (code),
  FOREIGN KEY (integrationProtocolCode)
  REFERENCES IntegrationProtocol (code)
);

CREATE TABLE IntegrationProfile (
  Id                      INT NOT NULL AUTO_INCREMENT,
  networkParticipantId    INT,
  name                    VARCHAR(256),
  integrationProtocolCode VARCHAR(70),
  status                  VARCHAR(35) CHECK (status IN ('Pending', 'Inactive', 'Suspended', 'Active')),
  createdDate             DATETIME DEFAULT CURRENT_TIMESTAMP,
  createdBy               VARCHAR(35),
  lastModifiedDate        DATETIME DEFAULT CURRENT_TIMESTAMP,
  lastModifiedBy          VARCHAR(35),
  PRIMARY KEY (Id),
  FOREIGN KEY (NetworkParticipantId)
  REFERENCES NetworkParticipant (Id),
  FOREIGN KEY (integrationProtocolCode)
  REFERENCES IntegrationProtocol (code)
);

CREATE TABLE IntegrationProfileAttribute (
  Id                             INT NOT NULL AUTO_INCREMENT,
  integrationProfileId           INT,
  integrationProfileAttrTypeCode VARCHAR(70),
  value                          VARCHAR(256),
  createdDate                    DATETIME DEFAULT CURRENT_TIMESTAMP,
  createdBy                      VARCHAR(35),
  lastModifiedDate               DATETIME DEFAULT CURRENT_TIMESTAMP,
  lastModifiedBy                 VARCHAR(35),
  PRIMARY KEY (Id),
  FOREIGN KEY (integrationProfileId)
  REFERENCES IntegrationProfile (Id),
  FOREIGN KEY (integrationProfileAttrTypeCode)
  REFERENCES IntegrationProfileAttributeType (code)
);

CREATE TABLE IntegrationProfileFormatAttrType (
  code             VARCHAR(70), -- is code and envelopeCode 1:1??? as we are making code PK
  envelopeCode     VARCHAR(70) CHECK (envelopeCode IN (
    'XML',
    'EDIFACT',
    'X.12',
    'CSV',
    'JSON')),
  description      VARCHAR(256),
  createdDate      DATETIME DEFAULT CURRENT_TIMESTAMP,
  createdBy        VARCHAR(35),
  lastModifiedDate DATETIME DEFAULT CURRENT_TIMESTAMP,
  lastModifiedBy   VARCHAR(35),
  PRIMARY KEY (code)
);

CREATE TABLE IntegrationProfileFormat (
  Id                   INT NOT NULL AUTO_INCREMENT,
  integrationProfileId INT,
  formatId             INT,
  transformerName      VARCHAR(512),
  active               BOOLEAN,
  createdDate          DATETIME DEFAULT CURRENT_TIMESTAMP,
  createdBy            VARCHAR(35),
  lastModifiedDate     DATETIME DEFAULT CURRENT_TIMESTAMP,
  lastModifiedBy       VARCHAR(35),
  PRIMARY KEY (Id),
  FOREIGN KEY (integrationProfileId)
  REFERENCES IntegrationProfile (Id),
  FOREIGN KEY (formatId)
  REFERENCES Format (Id)
);

CREATE TABLE IntegrationProfileFormatAttribute (
  Id                                   INT NOT NULL AUTO_INCREMENT,
  integrationProfileFormatId           INT,
  integrationProfileFormatAttrTypeCode VARCHAR(70),
  value                                VARCHAR(256),
  createdDate                          DATETIME DEFAULT CURRENT_TIMESTAMP,
  createdBy                            VARCHAR(35),
  lastModifiedDate                     DATETIME DEFAULT CURRENT_TIMESTAMP,
  lastModifiedBy                       VARCHAR(35),
  PRIMARY KEY (Id),
  FOREIGN KEY (integrationProfileFormatId)
  REFERENCES IntegrationProfileFormat (Id),
  FOREIGN KEY (integrationProfileFormatAttrTypeCode)
  REFERENCES IntegrationProfileFormatAttrType (code)
);

INSERT INTO `Network`.`NetworkParticipant`
(Id, type, globalId, name, name1, name2, status, statusDate, statusBy,
 createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES
  (null, 'Type 1', 'Globe Theater',
                                           'Name', 'Name 1', 'Name 2', 'Status', '1967-12-29 05:00:00', NULL,
                                           '2017-12-29 05:00:00', 'Created By', '2027-12-29 05:00:00', 'Modified By');

INSERT INTO `Network`.`Module`
(`code`, `description`, `createdBy`, `lastModifiedBy`)
VALUES
  ('Booking','moduleCode','Admin', 'Admin'),
  ('ShippingInstruction','moduleCode','Admin', 'Admin'),
  ('BillOfLading','moduleCode','Admin', 'Admin'),
  ('ContainerEvent','moduleCode','Admin', 'Admin'),
  ('eInvoice','moduleCode','Admin', 'Admin'),
  ('OceanSchedule','moduleCode','Admin', 'Admin');

INSERT INTO `Network`.`Context`
(`code`, `moduleCode`, `description`, `createdBy`, `lastModifiedBy`)
VALUES
  ('requestBooking','Booking',null,'Admin', 'Admin'),
  ('confirmBooking','Booking',null,'Admin', 'Admin'),
  ('submitSI','ShippingInstruction',null,'Admin', 'Admin'),
  ('publishBL','BillOfLading',null,'Admin', 'Admin'),
  ('publishContainerEvent','ContainerEvent',null,'Admin', 'Admin'),
  ('reportBKRR','Booking',null,'Admin', 'Admin'),
  ('functionalAck','ShippingInstruction',null,'Admin', 'Admin'),
  ('functionalAccept','ShippingInstruction',null,'Admin', 'Admin'),
  ('acceptInvR','eInvoice',null,'Admin', 'Admin'),
  ('acceptInvD','eInvoice',null,'Admin', 'Admin'),
  ('acceptInvP','eInvoice',null,'Admin', 'Admin'),
  ('acceptBookingRequest','Booking',null, 'Admin', 'Admin'),
  ('externalBKSuccess','Booking',null,'Admin', 'Admin'),
  ('externalBKError','Booking',null,'Admin', 'Admin'),
  ('publishSchedule','OceanSchedule',null,'Admin', 'Admin');

INSERT INTO `Network`.`Format`
(`Id`, `code`, `format`, `directionCode`, `envelopeCode`, `contextCode`, `description`, `inttraVersion`,
 `envelopeVersion`, `grouped`, `active`, `createdBy`, `lastModifiedBy`)
VALUES
  (null,'O_BR_XML_V_2_0_ACKANS','acceptBR','outbound','XML','acceptBookingRequest','APERAK2_XML_OUT_SAMSUNG','2','',FALSE,TRUE,'Admin', 'Admin'),
  (null,'APERAKD_XML_IN_DB','AcceptInvD','inbound','XML','acceptInvD','APERAKD_XML_IN_DB','1','',FALSE,TRUE,'Admin', 'Admin'),
  (null,'APERAKP_XML_OUT_SAMSUNG','AcceptInvP','outbound','XML','acceptInvP','APERAKP_XML_OUT_SAMSUNG','1','',TRUE,TRUE,'Admin', 'Admin'),
  (null,'APERAKR_XML_IN_DB','AcceptInvR','inbound','XML','acceptInvR','APERAKR_XML_IN_DB','1','',FALSE,TRUE,'Admin', 'Admin'),
  (null,'I_BK_301_4010_V_1_0','301','inbound','X12','confirmBooking','301_4010_IN','1','4010',TRUE,TRUE,'Admin', 'Admin'),
  (null,'I_BK_301_4010_N1','301','inbound','X12','confirmBooking','301_4010_IN_N1','1','4010',TRUE,TRUE,'Admin', 'Admin'),
  (null,'I_BK_301_4010_NYKS','301','inbound','X12','confirmBooking','301_4010_IN_NYKS','1','4010',TRUE,TRUE,'Admin', 'Admin'),
  (null,'O_BK_301_4010_V_1_0','301','outbound','X12','confirmBooking','301_4010_OUT','1','4010',TRUE,TRUE,'Admin', 'Admin'),
  (null,'O_BK_301_4010_DUPONT','301','outbound','X12','confirmBooking','301_4010_OUT_DUPONT','1','4010',TRUE,TRUE,'Admin', 'Admin'),
  (null,'O_BK_301_4010_PHILI','301','outbound','X12','confirmBooking','301_4010_OUT_PHILI','1','4010',TRUE,TRUE,'Admin', 'Admin'),
  (null,'O_BK_301_4010_ALLI','301','outbound','X12','confirmBooking','301_4010_OUT_ALLI','1','4010',TRUE,TRUE,'Admin', 'Admin'),
  (null,'3012_4010_OUT_LOWES','301','outbound','X12','confirmBooking','3012_4010_OUT_LOWES','1','4010',TRUE,TRUE,'Admin', 'Admin'),
  (null,'O_BK_301_5030_V_2_0','301','outbound','X12','confirmBooking','3012_5030_OUT','2','5030',FALSE,TRUE,'Admin', 'Admin'),
  (null,'3012_5040_OUT_LOWES','301','outbound','X12','confirmBooking','3012_5040_OUT_LOWES','1','5040',FALSE,TRUE,'Admin', 'Admin'),
  (null,'O_BK_301_4010_V_1_0_MIG_ALIAS_N1','301','outbound','X12','confirmBooking','301_4010_OUT_ALIAS_N1_BK2TOBK1','2','4010',FALSE,TRUE,'Admin', 'Admin'),
  (null,'O_BK_301_4010_V_1_0_MIG_N1','301','outbound','X12','confirmBooking','301_4010_OUT_N1_BK2TOBK1','2','4010',FALSE,TRUE,'Admin', 'Admin'),
  (null,'O_BK_301_004010_V_2_0_EXP','301','outbound','X12','confirmBooking','3012_4010_OUT_EXP','1','4010',FALSE,TRUE,'Admin', 'Admin'),
  (null,'I_BK_IFTMBC_D99B_V_1_0','IFTMBC','inbound','EDIFACT','confirmBooking','IFTMBC_D99B_IN','1','D99B',FALSE,TRUE,'Admin', 'Admin'),
  (null,'I_BK_IFTMBC_D99B_MEAU','IFTMBC','inbound','EDIFACT','confirmBooking','IFTMBC_D99B_IN_MAEU','1','D99B',FALSE,TRUE,'Admin', 'Admin'),
  (null,'I_BK_IFTMBC_D99B_N1','IFTMBC','inbound','EDIFACT','confirmBooking','IFTMBC_D99B_IN_N1','1','D99B',FALSE,TRUE,'Admin', 'Admin'),
  (null,'O_BK_FLAT_V_1_0','FFConf','outbound','FF','confirmBooking','IFTMBC_OUT_FF','1','',FALSE,TRUE,'Admin', 'Admin'),
  (null,'O_BK_XML_V_1_0','RespondBooking','outbound','XML','confirmBooking','BC_XML_OUT','1','',FALSE,TRUE,'Admin', 'Admin'),
  (null,'O_BK_IFTMBC_D99B_KN','IFTMBC','outbound','EDIFACT','confirmBooking','IFTMBC_D99B_OUT_KN','1','D99B',TRUE,TRUE,'Admin', 'Admin'),
  (null,'I_BK_IFTMBC_D99B_V_2_0','IFTMBC','inbound','EDIFACT','confirmBooking','IFTMBC2_D99B_IN','2','D99B',FALSE,TRUE,'Admin', 'Admin'),
  (null,'O_BK_IFTMBC_D99B_V_2_0','IFTMBC','outbound','EDIFACT','confirmBooking','IFTMBC2_D99B_OUT','2','',TRUE,TRUE,'Admin', 'Admin'),
  (null,'I_BK_IFTMBC_D99B_MIG','IFTMBC','inbound','EDIFACT','confirmBooking','IFTMBC2_D99B_IN_BC1TOBC2','2','D99B',TRUE,TRUE,'Admin', 'Admin'),
  (null,'O_BK_XML_V_2_0','RespondBooking','outbound','XML','confirmBooking','BC2_XML_OUT','2','',FALSE,TRUE,'Admin', 'Admin'),
  (null,'O_BK_FLAT_V_1_0_MIG','FFConf','outbound','FF','confirmBooking','IFTMBC_OUT_FF_BK2TOBK1','2','',FALSE,TRUE,'Admin', 'Admin'),
  (null,'O_BK_FLAT_V_1_0_MIG_TRANS','FFConf','outbound','FF','confirmBooking','IFTMBC_OUT_FF_TRANS_BK2TOBK1','2','',FALSE,TRUE,'Admin', 'Admin'),
  (null,'I_BC_XML_V_2_0','RespondBooking','inbound','XML','confirmBooking','BC2_XML_IN','2','',FALSE,TRUE,'Admin', 'Admin'),
  (null,'O_BK_2_0_ERROR','EMAIL','outbound','MIME','externalBKError','External  Format','2','',TRUE,TRUE,'Admin', 'Admin'),
  (null,'O_BK_2_0_SUCCESS','EMAIL','outbound','MIME','externalBKSuccess','Booking Success','2','',TRUE,TRUE,'Admin', 'Admin'),
  (null,'O_UN_APERAK_D99B_V_1_0','APERAK','outbound','EDIFACT','functionalAccept','APERAK_D99B_OUT','1','D99B',FALSE,TRUE,'Admin', 'Admin'),
  (null,'O_UN_XML_V_1_0','AcceptTransaction','outbound','XML','functionalAccept','APERAK_XML_OUT','1','',FALSE,TRUE,'Admin', 'Admin'),
  (null,'O_UN_997_4010_V_1_0','997','outbound','X12','functionalAck','997_4010_OUT','1','4010',TRUE,TRUE,'Admin', 'Admin'),
  (null,'I_UN_997_4010_V_1_0','997','inbound','X12','functionalAck','997 4010 1.0','1','4010',TRUE,TRUE,'Admin', 'Admin'),
  (null,'O_UN_997_5030_V_1_0','997','outbound','X12','functionalAck','997_5030_OUT','1','5030',TRUE,TRUE,'Admin', 'Admin'),
  (null,'ACK_XML_IN_DB','AcceptTransaction','inbound','XML','functionalAck','ACK_XML_IN_DB','1','',FALSE,TRUE,'Admin', 'Admin'),
  (null,'310_4010_XML_OUT','BillOfLading','outbound','XML','publishBL','310_4010_XML_OUT','2','4010',TRUE,TRUE,'Admin', 'Admin'),
  (null,'310_4010_XML_OUT_HONEY','BillOfLading','outbound','XML','publishBL','310_4010_XML_OUT_HONEY','2','4010',TRUE,TRUE,'Admin', 'Admin'),
  (null,'310_4010_XML_OUT_GTN','BillOfLading','outbound','XML','publishBL','310_4010_XML_OUT_GTN','2','4010',TRUE,TRUE,'Admin', 'Admin'),
  (null,'310_4010_XML_OUT_GP','BillOfLading','outbound','XML','publishBL','310_4010_XML_OUT_GP','2','4010',TRUE,TRUE,'Admin', 'Admin'),
  (null,'IFTMCS_D99B_XML_IN','IFTMCS','inbound','EDIFACT','publishBL','IFTMCS_D99B_XML_IN','2','D99B',FALSE,TRUE,'Admin', 'Admin'),
  (null,'IFTMCS_D99B_XML_OUT','IFTMCS','outbound','EDIFACT','publishBL','IFTMCS_D99B_XML_OUT','2','D99B',TRUE,TRUE,'Admin', 'Admin'),
  (null,'BL_XML_OUT','BillOfLading','outbound','XML','publishBL','BL_XML_OUT','2','',FALSE,TRUE,'Admin', 'Admin'),
  (null,'BL_XML_OUT_DESC','BillOfLading','outbound','XML','publishBL','BL_XML_OUT_DESC','2','',FALSE,TRUE,'Admin', 'Admin'),
  (null,'I_TT_315_4010_V_1_0','315','inbound','X12','publishContainerEvent','315_4010_IN','1','4010',TRUE,TRUE,'Admin', 'Admin'),
  (null,'O_TT_315_4010_V_1_0','315','outbound','X12','publishContainerEvent','315_4010_OUT','1','4010',TRUE,TRUE,'Admin', 'Admin'),
  (null,'O_TT_315_4010_DUPONT','315','outbound','X12','publishContainerEvent','315_4010_OUT_DUPONT','1','4010',TRUE,TRUE,'Admin', 'Admin'),
  (null,'315_4010_OUT_PIER1','315','outbound','X12','publishContainerEvent','315_4010_OUT_PIER1','1','4010',TRUE,TRUE,'Admin', 'Admin'),
  (null,'I_TT_IFTSTA_D99B_V_1_0','IFTSTA','inbound','EDIFACT','publishContainerEvent','IFTSTA_D99B_IN','1','D99B',TRUE,TRUE,'Admin', 'Admin'),
  (null,'O_TT_IFTSTA_D99B_V_1_0','IFTSTA','outbound','EDIFACT','publishContainerEvent','IFTSTA_D99B_OUT','1','D99B',TRUE,TRUE,'Admin', 'Admin'),
  (null,'O_TT_XML_V_1_0','Status','outbound','XML','publishContainerEvent','STATUS_XML_OUT','1','',TRUE,TRUE,'Admin', 'Admin'),
  (null,'O_TT_FLAT_TRANS','FFCE','outbound','FF','publishContainerEvent','IFTSTA_OUT_TRANS','1','',TRUE,TRUE,'Admin', 'Admin'),
  (null,'O_TT_FLAT_V_1_0','FFCE','outbound','FF','publishContainerEvent','IFTSTA_OUT_FF','1','',TRUE,TRUE,'Admin', 'Admin'),
  (null,'STATUS_XML_OUT_AGILITY','Status','outbound','XML','publishContainerEvent','STATUS_XML_OUT_AGILITY','1','',TRUE,TRUE,'Admin', 'Admin'),
  (null,'STATUS_XML_OUT_OCS','Status','outbound','XML','publishContainerEvent','STATUS_XML_OUT_OCS','1','',TRUE,TRUE,'Admin', 'Admin'),
  (null,'I_SC_IFTSAI_D99B_V_1_0','IFTSAI','inbound','EDIFACT','publishSchedule','IFTSAI_D99B_IN','1','D99B',TRUE,TRUE,'Admin', 'Admin'),
  (null,'IFTSAI_XML_IN','SailingSchedule','inbound','XML','publishSchedule','IFTSAI_XML_IN','1','',TRUE,TRUE,'Admin', 'Admin'),
  (null,'IFTSAI_FF_IN_CSV','FFSailingSched','inbound','FF','publishSchedule','IFTSAI_FF_IN_CSV','1','',FALSE,TRUE,'Admin', 'Admin'),
  (null,'IFTSAI_D99B_OUT','IFTSAI','outbound','EDIFACT','publishSchedule','IFTSAI_D99B_OUT','1','D99B',TRUE,TRUE,'Admin', 'Admin'),
  (null,'IFTSAI_XML_OUT','SailingSchedule','outbound','XML','publishSchedule','IFTSAI_XML_OUT','1','',TRUE,TRUE,'Admin', 'Admin'),
  (null,'IFTSAI_D99B_OUT_AGILITY','IFTSAI','outbound','EDIFACT','publishSchedule','IFTSAI_D99B_OUT_AGILITY','1','D99B',TRUE,TRUE,'Admin', 'Admin'),
  (null,'IFTSAI_D99B_OUT_KN','IFTSAI','outbound','EDIFACT','publishSchedule','IFTSAI_D99B_OUT_KN','1','D99B',TRUE,TRUE,'Admin', 'Admin'),
  (null,'IFTSAI_CSV_OUT','CSVSched','outbound','FF','publishSchedule','IFTSAI_CSV_OUT','1','',TRUE,TRUE,'Admin', 'Admin'),
  (null,'O_UN_990_4010_V_1_0','990','outbound','X12','reportBKRR','990_4010_OUT','1','4010',FALSE,TRUE,'Admin', 'Admin'),
  (null,'O_UN_990_4010_V_2_0','990','outbound','X12','reportBKRR','9902_4010_OUT','2','4010',FALSE,TRUE,'Admin', 'Admin'),
  (null,'I_BK_300_4010_V_1_0','300','inbound','X12','requestBooking','300_4010_IN','1','4010',FALSE,TRUE,'Admin', 'Admin'),
  (null,'I_BK_300_4010_DUPONT','300','inbound','X12','requestBooking','300_4010_IN_DUPONT','1','4010',TRUE,TRUE,'Admin', 'Admin'),
  (null,'O_BK_300_4010_V_1_0','300','outbound','X12','requestBooking','300_4010_OUT','1','4010',TRUE,TRUE,'Admin', 'Admin'),
  (null,'O_BK_300_4010_NYK','300','outbound','X12','requestBooking','300_4010_OUT_NYK','1','4010',TRUE,TRUE,'Admin', 'Admin'),
  (null,'O_BK_300_4010_ZIM','300','outbound','X12','requestBooking','300_4010_OUT_ZIM','1','4010',TRUE,TRUE,'Admin', 'Admin'),
  (null,'I_BK_300_5030_V_2_0','300','inbound','X12','requestBooking','3002_5030_IN','2','5030',FALSE,TRUE,'Admin', 'Admin'),
  (null,'I_BK_300_5030_V_2_0_MIG','300','inbound','X12','requestBooking','3002_5030_IN_BK2TOBK1','2','5030',FALSE,TRUE,'Admin', 'Admin'),
  (null,'I_BK_300_4010_V_1_0_MIG','300','inbound','X12','requestBooking','300_4010_IN_BK1TOBK2','2','4010',FALSE,TRUE,'Admin', 'Admin'),
  (null,'I_BK_IFTMBF_D99B_V_1_0','IFTMBF','inbound','EDIFACT','requestBooking','IFTMBF_D99B_IN','1','D99B',FALSE,TRUE,'Admin', 'Admin'),
  (null,'I_BK_IFTMBF_D99B_SMBN','IFTMBF','inbound','EDIFACT','requestBooking','IFTMBF_D99B_IN_SMBN','1','D99B',FALSE,TRUE,'Admin', 'Admin'),
  (null,'I_BK_IFTMBF_D99B_N1','IFTMBF','inbound','EDIFACT','requestBooking','IFTMBF_D99B_IN_N1','1','D99B',FALSE,TRUE,'Admin', 'Admin'),
  (null,'I_BK_FLAT_V_1_0','FFConf','inbound','FF','requestBooking','IFTMBF_IN_FF','1','',FALSE,TRUE,'Admin', 'Admin'),
  (null,'IFTMBF2_D99B_OUT_COSCO','IFTMBF','outbound','EDIFACT','requestBooking','IFTMBF2_D99B_OUT_COSCO','2','D99B',TRUE,TRUE,'Admin', 'Admin'),
  (null,'IFTMBF2_D99B_OUT_KLINE','IFTMBF','outbound','EDIFACT','requestBooking','IFTMBF2_D99B_OUT_KLINE','2','D99B',TRUE,TRUE,'Admin', 'Admin'),
  (null,'IFTMBFS_D99B_OUT_V20','IFTMBF','outbound','EDIFACT','requestBooking','IFTMBFS_D99B_OUT_V20','1','D99B',TRUE,TRUE,'Admin', 'Admin'),
  (null,'IFTMBFS_D99B_OUT_UASC_V20','IFTMBF','outbound','EDIFACT','requestBooking','IFTMBFS_D99B_OUT_UASC_V20','1','D99B',TRUE,TRUE,'Admin', 'Admin'),
  (null,'IFTMBF2_D99B_IN_V20','IFTMBF','inbound','EDIFACT','requestBooking','IFTMBF2_D99B_IN_V20','2','D99B',TRUE,TRUE,'Admin', 'Admin'),
  (null,'IFTMBF2_D99B_IN_V20_NVO','IFTMBF','inbound','EDIFACT','requestBooking','IFTMBF2_D99B_IN_V20_NVO','2','D99B',TRUE,TRUE,'Admin', 'Admin'),
  (null,'I_SI_304_4010_V_1_0','304','inbound','X12','submitSI','304_4010_IN_SI3','1','4010',TRUE,TRUE,'Admin', 'Admin'),
  (null,'I_SI_304_4010_OCS','304','inbound','X12','submitSI','304_4010_IN_OCS','1','4010',TRUE,TRUE,'Admin', 'Admin'),
  (null,'I_SI_304_4010_DUPONT','304','inbound','X12','submitSI','304_4010_IN_DUPONT','1','4010',TRUE,TRUE,'Admin', 'Admin'),
  (null,'I_SI_304_4010_ECS','304','inbound','X12','submitSI','304_4010_IN_ECS','1','4010',TRUE,TRUE,'Admin', 'Admin'),
  (null,'O_SI_304_4010_ACT','304','outbound','X12','submitSI','304_4010_OUT_ACT','1','4010',TRUE,TRUE,'Admin', 'Admin'),
  (null,'O_SI_304_4010_V_1_0','304','outbound','X12','submitSI','304_4010_OUT','1','4010',TRUE,TRUE,'Admin', 'Admin'),
  (null,'O_SI_304_4010_N1','304','outbound','X12','submitSI','304_4010_OUT_N1','1','4010',TRUE,TRUE,'Admin', 'Admin'),
  (null,'304_4010_IN_SI3_BDP','304','inbound','X12','submitSI','304_4010_IN_SI3_BDP','1','4010',TRUE,TRUE,'Admin', 'Admin'),
  (null,'304_4010_IN_SI3_SHIPCO','304','inbound','X12','submitSI','304_4010_IN_SI3_SHIPCO','1','4010',TRUE,TRUE,'Admin', 'Admin'),
  (null,'304_4010_IN_SI3_COLLAPSE','304','inbound','X12','submitSI','304_4010_IN_SI3_COLLAPSE','1','4010',TRUE,TRUE,'Admin', 'Admin'),
  (null,'304_4010_IN_SI3_OCS','304','inbound','X12','submitSI','304_4010_IN_SI3_OCS','1','4010',TRUE,TRUE,'Admin', 'Admin'),
  (null,'I_SI_IFTMIN_D99B_V_1_0','IFTMIN','inbound','EDIFACT','submitSI','IFTMIN_D99B_IN','1','D99B',TRUE,TRUE,'Admin', 'Admin'),
  (null,'I_BK_IFTMIN_D99B_V_1_0','IFTMIN','inbound','EDIFACT','submitSI','IFTMIN_D99B_IN_BKG','1','D99B',TRUE,TRUE,'Admin', 'Admin'),
  (null,'I_SI_XML_V_1_0','ShippingInstruction','inbound','XML','submitSI','SI_XML_IN','1','',FALSE,TRUE,'Admin', 'Admin'),
  (null,'I_SI_FLAT_V_1_0','FFSI','inbound','FF','submitSI','IFTMIN_IN_FF','1','',FALSE,TRUE,'Admin', 'Admin'),
  (null,'I_SI_XML_FMS_N1','ShippingInstruction','inbound','XML','submitSI','SI_XML_IN_FMS_N1','1','',FALSE,TRUE,'Admin', 'Admin'),
  (null,'I_SI_IFTMIN_D99B_SANSF','IFTMIN','inbound','EDIFACT','submitSI','IFTMIN_D99B_IN_SANSF','1','D99B',TRUE,TRUE,'Admin', 'Admin'),
  (null,'O_SI_IFTMIN_D99B_V_1_0','IFTMIN','outbound','EDIFACT','submitSI','IFTMIN_D99B_OUT','1','D99B',TRUE,TRUE,'Admin', 'Admin'),
  (null,'O_SI_IFTMIN_D99B_N1','IFTMIN','outbound','EDIFACT','submitSI','IFTMIN_D99B_OUT_N1','1','D99B',TRUE,TRUE,'Admin', 'Admin'),
  (null,'O_SI_IFTMIN_D99B_ACT','IFTMIN','outbound','EDIFACT','submitSI','IFTMIN_D99B_OUT_ACT','1','D99B',TRUE,TRUE,'Admin', 'Admin'),
  (null,'IFTMIN_D99B_OUT_SI3','IFTMIN','outbound','EDIFACT','submitSI','IFTMIN_D99B_OUT_SI3','1','D99B',TRUE,TRUE,'Admin', 'Admin'),
  (null,'IFTMINS_D99B_IN','IFTMIN','inbound','EDIFACT','submitSI','IFTMINS_D99B_IN','1','D99B',FALSE,TRUE,'Admin', 'Admin'),
  (null,'IFTMINS_D99B_OUT','IFTMIN','outbound','EDIFACT','submitSI','IFTMINS_D99B_OUT','1','D99B',TRUE,TRUE,'Admin', 'Admin'),
  (null,'IFTMINS_FF_OUT','FFSI','outbound','FF','submitSI','IFTMINS_FF_OUT','1','D99B',TRUE,TRUE,'Admin', 'Admin'),
  (null,'IFTMIN_D99B_IN_PANALPINA','IFTMIN','inbound','EDIFACT','submitSI','IFTMIN_D99B_IN_PANALPINA','1','D99B',TRUE,TRUE,'Admin', 'Admin'),
  (null,'IFTMINS_D99B_IN_V20','IFTMIN','inbound','EDIFACT','submitSI','IFTMINS_D99B_IN_V20','1','D99B',FALSE,TRUE,'Admin', 'Admin'),
  (null,'IFTMINS_D99B_OUT_V20','IFTMIN','outbound','EDIFACT','submitSI','IFTMINS_D99B_OUT_V20','1','D99B',TRUE,TRUE,'Admin', 'Admin'),
  (null,'IFTMINS_D99B_OUT_MOLU_V20','IFTMIN','outbound','EDIFACT','submitSI','IFTMINS_D99B_OUT_MOLU_V20','1','D99B',TRUE,TRUE,'Admin', 'Admin'),
  (null,'IFTMINS_D99B_IN_KN_V20','IFTMIN','inbound','EDIFACT','submitSI','IFTMINS_D99B_IN_KN_V20','1','D99B',FALSE,TRUE,'Admin', 'Admin'),
  (null,'IFTMIN_D99B_IN_ASIATRADE','IFTMIN','inbound','EDIFACT','submitSI','IFTMIN_D99B_IN_ASIATRADE','1','D99B',TRUE,TRUE,'Admin', 'Admin'),
  (null,'IFTMINS_D99B_IN_PANA_V20','IFTMIN','inbound','EDIFACT','submitSI','IFTMINS_D99B_IN_PANA_V20','1','D99B',FALSE,TRUE,'Admin', 'Admin'),
  (null,'SI_XML_IN_JBS','ShippingInstruction','inbound','XML','submitSI','SI_XML_IN_JBS','1','',FALSE,TRUE,'Admin', 'Admin'),
  (null,'SI_XML_IN_SI3','ShippingInstruction','inbound','XML','submitSI','SI_XML_IN_SI3','1','',FALSE,TRUE,'Admin', 'Admin'),
  (null,'IFTMIN_D99B_IN_VGM','IFTMIN','inbound','EDIFACT','submitSI','IFTMIN_D99B_IN_VGM','1','D99B',TRUE,TRUE,'Admin', 'Admin'),
  (null,'SI_XML_IN_VGM','ShippingInstruction','inbound','XML','submitSI','SI_XML_IN_VGM','1','',FALSE,TRUE,'Admin', 'Admin');


INSERT INTO `IntegrationProtocol` (`code`,`transportCode`,`description`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`)
VALUES
  ('APIOauth','SMS','',NULL,NULL,NULL,NULL),
  ('APISimple','HTTP','',NULL,NULL,NULL,NULL),
  ('MFT_AS2','Email','',NULL,NULL,NULL,NULL),
  ('MFT_FTP','HTTP','',NULL,NULL,NULL,NULL);

INSERT INTO `Network`.`IntegrationProfileAttributeType`
(`code`, `integrationProtocolCode`, `description`, `createdBy`, `lastModifiedBy`)
VALUES ('FTP_ID',"APISimple","Test Profile Attr",'Admin', 'Admin'),
  ('mftId',"APISimple","Test Profile Attr",'Admin', 'Admin'),
  ('ediId',"APISimple","Test Profile Attr",'Admin', 'Admin'),
  ('senderId',"APISimple","Test Profile Attr",'Admin', 'Admin'),
  ('directoryRoot',"APISimple","Test Profile Attr",'Admin', 'Admin');


INSERT INTO `Network`.`IntegrationProfileFormatAttrType`
(`code`, `envelopeCode`, `description`, `createdBy`, `lastModifiedBy`)
VALUES
  ('FTP_ID','XML','blah','Admin', 'Admin'),
  ('mftId','XML','blah','Admin', 'Admin'),
  ('ediId','XML','blah','Admin', 'Admin');

INSERT INTO `Network`.`IntegrationProfile`
(`Id`, `networkParticipantId`, `name`, `integrationProtocolCode`, `status`, `createdBy`, `lastModifiedBy`)
VALUES
  (null,1,'sample','APISimple','Active','Admin', 'Admin');