INSERT INTO ParticipantAlias
SELECT * FROM Alias WHERE refType = 'PARTICIPANT';

INSERT INTO LocationAlias
SELECT * FROM Alias WHERE refType = 'LOCATION';

DROP TABLE 'Alias';