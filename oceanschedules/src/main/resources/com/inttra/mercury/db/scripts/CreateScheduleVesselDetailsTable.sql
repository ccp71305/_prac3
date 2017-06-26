USE Network;

DROP TABLE IF EXISTS ScheduleVesselDetails;

CREATE TABLE ScheduleVesselDetails (
  vesselName            VARCHAR(50),
  imoNumber             NVARCHAR(7),
  operator              VARCHAR(50),
  callSign              VARCHAR(13),
  flagName              NVARCHAR(50),
  yearBuilt             VARCHAR(4),
  groupBeneficialOwner  VARCHAR(50),
  teuCount              INT,
  grossTonnage          INT,
  length                DECIMAL(6,3),
  breadth               DECIMAL(6,3),
  registeredOwner       VARCHAR(50),
  vesselStatus          VARCHAR(255),
  vesselStatusDate      NVARCHAR(8),
  previousVesselName    VARCHAR(50),
  vesselTypeGroup       VARCHAR(60),
  registryPort          VARCHAR(50),
  draught               DECIMAL(6,3),
  PRIMARY KEY (imoNumber)
);
