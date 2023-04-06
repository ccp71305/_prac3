-- Insert ELB Provider Network participant -  CVT
INSERT INTO Network.NetworkParticipant (globalId, name, name1, name2, registered, headquarter, globalParentId, status, createdDate, createdBy, lastModifiedDate, lastModifiedBy, inttraCompanyId)
VALUES(NULL, 'Wave BL', 'Wave BL', '', 1, 1, NULL, 'Active', CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin', 1018100);  -- Inttra Company Id reserved FOR Wave BL


INSERT INTO Network.Address (NetworkParticipantId, `type`, street1, street2, street3, postalCode, city, subdivision, country, latitude, longitude, geoLocationId, url, lastModifiedDate, lastModifiedBy)
VALUES((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = 1018100), 'Primary', '1 Upper Pond Rd', '', '', '07054', 'Parsippany', 'New Jersey', 'UNITED STATES', '', '', '', '', CURRENT_TIMESTAMP, 'Admin'); -- Dummy Address TO be updated later


INSERT INTO Network.Identifier (NetworkParticipantId, `type`, effectiveFrom, effectiveUntil, value, lastModifiedDate, lastModifiedBy)
VALUES((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = 1018100), 'inttraCompanyId', CURRENT_TIMESTAMP, NULL, '879887', CURRENT_TIMESTAMP, 'Admin');

INSERT INTO Network.NetworkFunction (networkParticipantId, functionCode, active, lastModifiedDate, lastModifiedBy)
VALUES((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = 1018100), 'EBillOfLadingProvider', 1, CURRENT_TIMESTAMP, 'Admin');