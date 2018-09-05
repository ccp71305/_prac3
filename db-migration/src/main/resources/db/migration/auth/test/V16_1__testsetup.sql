INSERT INTO `User`
(userId, login, networkParticipantId, firstName, surName, companyName, emailAddress, primaryPhone, lastModifiedDate, lastModifiedBy)
VALUES(null, 'devtest@inttra.com', 119, 'dev', 'test', 'INTTRA', 'devtest@inttra.com', '+1 (123) 456 7890', '2017-10-12 00:00:00', '');

INSERT INTO UserRole
(userId, `role`, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt)
VALUES((select userId from User where login = 'devtest@inttra.com'), 'CAM_USER', '2017-10-12 00:00:00', null, 'Admin', '2017-10-12 00:00:00');

INSERT INTO UserRole
(userId, `role`, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt)
VALUES((select userId from User where login = 'devtest@inttra.com'), 'NETWORK_USER', '2017-10-12 00:00:00', null, 'Admin', '2017-10-12 00:00:00');

INSERT INTO Network.Address
(Id, NetworkParticipantId, `type`, street1, street2, street3, postalCode, city, subdivision, country, latitude, longitude, geoLocationId, url, lastModifiedDate, lastModifiedBy)
VALUES(null, 119, 'Primary', '1 Upper Pond Rd', NULL, NULL, NULL, 'Parsippany', 'New Jersey', 'USA', NULL, NULL, 'USPPY', NULL, '2018-03-15 17:19:12.000', 'Admin');

