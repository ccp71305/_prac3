INSERT INTO Network.`User`
(userId, login, networkParticipantId, firstName, surName, companyName, emailAddress, primaryPhone, lastModifiedDate, lastModifiedBy)
VALUES(null, 'devtest@inttra.com', 119, 'dev', 'test', 'INTTRA', 'devtest@inttra.com', '+1 (123) 456 7890', '2017-10-12 00:00:00', '');

INSERT INTO Network.`User`
(userId, login, networkParticipantId, firstName, surName, companyName, emailAddress, primaryPhone, lastModifiedDate, lastModifiedBy)
VALUES(null, 'mark@jas.com', 191, 'mark', 'assistant', 'JAS Forwarding (Netherlands) BV', 'mark@jas.com', '+1 (123) 456 7890', '2017-10-12 00:00:00', '');

INSERT INTO Network.UserRole
(userId, `role`, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt)
VALUES((select userId from Network.User where login = 'devtest@inttra.com'), 'CAM_USER', '2017-10-12 00:00:00', null, 'Admin', '2017-10-12 00:00:00');

INSERT INTO Network.UserRole
(userId, `role`, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt)
VALUES((select userId from Network.User where login = 'devtest@inttra.com'), 'NETWORK_USER', '2017-10-12 00:00:00', null, 'Admin', '2017-10-12 00:00:00');

INSERT INTO Network.UserRole
(userId, `role`, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt)
VALUES((select userId from Network.User where login = 'mark@jas.com'), 'CAM_USER', '2017-10-12 00:00:00', null, 'Admin', '2017-10-12 00:00:00');

INSERT INTO Network.UserRole
(userId, `role`, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt)
VALUES((select userId from Network.User where login = 'mark@jas.com'), 'NETWORK_USER', '2017-10-12 00:00:00', null, 'Admin', '2017-10-12 00:00:00');
