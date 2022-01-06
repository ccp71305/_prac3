-- DEL-4922 Add new locations to Master
INSERT INTO Network.Location
(countryReferenceId, subdivisionReferenceId, standardName, latitude, longitude, statusCode, statusDate, statusBy, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES(1945, 1738, 'Ashdod Southport Terminal', null, null, 'Active', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 'admin');

INSERT INTO Network.LocationIdentifier
(locationReferenceId, `type`, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES((SELECT LAST_INSERT_ID()), 'UNLOCODE', 'ILAST', CURRENT_TIMESTAMP, NULL , CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 'admin');



INSERT INTO Network.Location
(countryReferenceId, subdivisionReferenceId, standardName, latitude, longitude, statusCode, statusDate, statusBy, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES(1945, 1739, 'HAIFA BAYPORT TERMINAL', null, null, 'Active', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 'admin');

INSERT INTO Network.LocationIdentifier
(locationReferenceId, `type`, value, effectiveFrom, effectiveUntil, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES((SELECT LAST_INSERT_ID()), 'UNLOCODE', 'ILHBT', CURRENT_TIMESTAMP, NULL , CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 'admin');



