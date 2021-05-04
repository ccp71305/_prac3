INSERT INTO Network.Location (countryReferenceId, subdivisionReferenceId, standardName, latitude, longitude, statusCode, statusDate, statusBy, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES(1947, 1766, 'Tihi', NULL, NULL, 'active', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 'admin');

SELECT @id:=LAST_INSERT_ID();

INSERT INTO Network.LocationIdentifier
(locationReferenceId, `type`, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES(@id, 'UNLOCODE', 'INTI3', '2020-05-01 00:00:00.0', NULL, CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 'admin');


INSERT INTO Network.LocationFunction
(locationReferenceId, functionCode, createdDate, createdBy, lastModifiedDate, lastModifiedBy, active)
VALUES(@id, 'roadTerminal', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 'admin', 1);
