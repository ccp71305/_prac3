USE Network;

DROP TABLE IF EXISTS ScheduleRecentSearch;

CREATE TABLE ScheduleRecentSearch (
  Id                    INT NOT NULL AUTO_INCREMENT,
  userId                INT NOT NULL,
  searchType            VARCHAR(35),
  recentSearchJson      MEDIUMTEXT,
  lastModifiedTimestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (Id)
);

ALTER TABLE ScheduleRecentSearch ADD UNIQUE userIdsearchType(userId, searchType);
