USE Network;

DROP TABLE IF EXISTS ScheduleUserData;

CREATE TABLE ScheduleUserData (
  userId                INT NOT NULL,
  userDataType          VARCHAR(35),
  content               MEDIUMTEXT NOT NULL,
  lastModifiedTimestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (userId, userDataType)
);

