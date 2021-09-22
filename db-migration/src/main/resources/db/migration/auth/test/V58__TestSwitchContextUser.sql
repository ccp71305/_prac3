
INSERT INTO `User`
(login, password, networkParticipantId, loginFailure, firstName, surName, companyName, emailAddress, primaryPhone, lastModifiedDate, lastModifiedBy, userStatus, userType, idpProvider)
VALUES('devsudoadmin@inttra.com', '$2a$10$5s0V9JWr1xV8wsYzTzq9G.vVoxb4bhuAB8CK.iK/EW7zPCchnr/ia', 119, 0, 'dev', 'test', 'INTTRA', 'devsudoadmin@inttra.com', '+1 (123) 456 7890', CURRENT_TIMESTAMP, '', 'ACTIVE', 'New', 'INTTRA');

INSERT INTO Network.UserCompany
(userId, inttraCompanyId, preferred, lastModifiedDate, lastModifiedBy)
VALUES((select userId from User where login = 'devsudoadmin@inttra.com'), 1000, 1, CURRENT_TIMESTAMP, '');

INSERT INTO UserRole (userId, `role`, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt)
VALUES ((select userId from User where login = 'devsudoadmin@inttra.com'), 'NETWORK_USER', CURRENT_TIMESTAMP, null, 'Admin', CURRENT_TIMESTAMP);

INSERT INTO UserRole (userId, `role`, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt)
VALUES ((select userId from User where login = 'devsudoadmin@inttra.com'), 'NETWORK_ADMIN', CURRENT_TIMESTAMP, null, 'Admin', CURRENT_TIMESTAMP);

INSERT INTO UserRole (userId, `role`, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt)
VALUES ((select userId from User where login = 'devsudoadmin@inttra.com'), 'SUDO_ADMIN', CURRENT_TIMESTAMP, null, 'Admin', CURRENT_TIMESTAMP);


INSERT INTO `User`
(login, password, networkParticipantId, loginFailure, firstName, surName, companyName, emailAddress, primaryPhone, lastModifiedDate, lastModifiedBy, userStatus, userType, idpProvider)
VALUES('devsuperadmin@inttra.com', '$2a$10$5s0V9JWr1xV8wsYzTzq9G.vVoxb4bhuAB8CK.iK/EW7zPCchnr/ia', 119, 0, 'dev', 'test', 'INTTRA', 'devsuperadmin@inttra.com', '+1 (123) 456 7890', CURRENT_TIMESTAMP, '', 'ACTIVE', 'New', 'INTTRA');

INSERT INTO Network.UserCompany
(userId, inttraCompanyId, preferred, lastModifiedDate, lastModifiedBy)
VALUES((select userId from User where login = 'devsuperadmin@inttra.com'), 1000, 1, CURRENT_TIMESTAMP, '');

INSERT INTO UserRole (userId, `role`, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt)
VALUES ((select userId from User where login = 'devsuperadmin@inttra.com'), 'NETWORK_USER', CURRENT_TIMESTAMP, null, 'Admin', CURRENT_TIMESTAMP);

INSERT INTO UserRole (userId, `role`, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt)
VALUES ((select userId from User where login = 'devsuperadmin@inttra.com'), 'NETWORK_ADMIN', CURRENT_TIMESTAMP, null, 'Admin', CURRENT_TIMESTAMP);

INSERT INTO UserRole (userId, `role`, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt)
VALUES ((select userId from User where login = 'devsuperadmin@inttra.com'), 'SUPER_ADMIN', CURRENT_TIMESTAMP, null, 'Admin', CURRENT_TIMESTAMP);

INSERT INTO UserRole (userId, `role`, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt)
VALUES ((select userId from User where login = 'devsuperadmin@inttra.com'), 'SUDO_ADMIN', CURRENT_TIMESTAMP, null, 'Admin', CURRENT_TIMESTAMP);



INSERT INTO `User`
(login, password, networkParticipantId, loginFailure, firstName, surName, companyName, emailAddress, primaryPhone, lastModifiedDate, lastModifiedBy, userStatus, userType, idpProvider)
VALUES('devsuperadmin2@inttra.com', '$2a$10$5s0V9JWr1xV8wsYzTzq9G.vVoxb4bhuAB8CK.iK/EW7zPCchnr/ia', 119, 0, 'dev', 'test', 'INTTRA', 'devsuperadmin2@inttra.com', '+1 (123) 456 7890', CURRENT_TIMESTAMP, '', 'ACTIVE', 'New', 'INTTRA');

INSERT INTO Network.UserCompany
(userId, inttraCompanyId, preferred, lastModifiedDate, lastModifiedBy)
VALUES((select userId from User where login = 'devsuperadmin2@inttra.com'), 1000, 1, CURRENT_TIMESTAMP, '');

INSERT INTO UserRole (userId, `role`, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt)
VALUES ((select userId from User where login = 'devsuperadmin2@inttra.com'), 'NETWORK_USER', CURRENT_TIMESTAMP, null, 'Admin', CURRENT_TIMESTAMP);

INSERT INTO UserRole (userId, `role`, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt)
VALUES ((select userId from User where login = 'devsuperadmin2@inttra.com'), 'SUDO_ADMIN', CURRENT_TIMESTAMP, null, 'Admin', CURRENT_TIMESTAMP);

INSERT INTO UserRole (userId, `role`, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt)
VALUES ((select userId from User where login = 'devsuperadmin2@inttra.com'), 'SUPER_ADMIN', CURRENT_TIMESTAMP, null, 'Admin', CURRENT_TIMESTAMP);


INSERT INTO `User`
(login, password, networkParticipantId, loginFailure, firstName, surName, companyName, emailAddress, primaryPhone, lastModifiedDate, lastModifiedBy, userStatus, userType, idpProvider)
VALUES('devuser@inttra.com', '$2a$10$5s0V9JWr1xV8wsYzTzq9G.vVoxb4bhuAB8CK.iK/EW7zPCchnr/ia', 119, 0, 'dev', 'test', 'INTTRA', 'devuser@inttra.com', '+1 (123) 456 7890', CURRENT_TIMESTAMP, '', 'ACTIVE', 'New', 'INTTRA');

INSERT INTO Network.UserCompany
(userId, inttraCompanyId, preferred, lastModifiedDate, lastModifiedBy)
VALUES((select userId from User where login = 'devuser@inttra.com'), 1000, 1, CURRENT_TIMESTAMP, '');

INSERT INTO UserRole (userId, `role`, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt)
VALUES ((select userId from User where login = 'devuser@inttra.com'), 'NETWORK_USER', CURRENT_TIMESTAMP, null, 'Admin', CURRENT_TIMESTAMP);