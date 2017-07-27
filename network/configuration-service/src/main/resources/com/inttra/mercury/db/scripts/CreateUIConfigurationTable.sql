USE Network;

DROP TABLE IF EXISTS UIConfiguration;

CREATE TABLE UIConfiguration (
  name                  VARCHAR(120),
  value                 VARCHAR(120),
  lastModifiedTimestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (name)
);

insert into UIConfiguration(name, value, lastModifiedTimestamp) values
('oceanScheduleEnabled', 'false', CURRENT_TIMESTAMP),
('blueHeaderBarEnabled', 'false', CURRENT_TIMESTAMP),
('vesselAPIEnabled', 'false', CURRENT_TIMESTAMP),
('integrationProfileEnabled', 'false', CURRENT_TIMESTAMP),
('geographyEnabled', 'false', CURRENT_TIMESTAMP),
('progressiveRenderingEnabled', 'false', CURRENT_TIMESTAMP),
('authClientId', 'AppianWaySvcs', CURRENT_TIMESTAMP),
('enableOdex', 'false', CURRENT_TIMESTAMP);