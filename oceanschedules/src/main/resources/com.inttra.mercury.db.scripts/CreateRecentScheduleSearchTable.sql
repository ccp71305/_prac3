USE Network;

DROP TABLE IF EXISTS ScheduleRecentSearch;

CREATE TABLE ScheduleRecentSearch (
  userId                INT NOT NULL,
  searchType            VARCHAR(35),
  recentSearchJson      MEDIUMTEXT,
  lastModifiedTimestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (userId, searchType)
);

