USE Network;

DROP TABLE IF EXISTS ScheduleUserPreference;

CREATE TABLE ScheduleUserPreference (
  userId                INT NOT NULL,
  userPreferenceJson    MEDIUMTEXT,
  lastModifiedTimestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (userId)
);

