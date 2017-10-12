INSERT INTO Network.`Role`
(`role`, module, description, lastModifiedDate, lastModifiedBy)
VALUES('NETWORK_ADMIN', 'Network', 'Network Admin Role', '2017-10-12 00:00:00', '');

INSERT INTO Network.`Role`
(`role`, module, description, lastModifiedDate, lastModifiedBy)
VALUES('NETWORK_USER', 'Network', 'Network User Role', '2017-10-12 00:00:00', '');

INSERT INTO Network.`Role`
(`role`, module, description, lastModifiedDate, lastModifiedBy)
VALUES('OCEANSCHEDULE_USER', 'OceanSchedule', 'OS User Role', '2017-10-12 00:00:00', '');

INSERT INTO Network.`Role`
(`role`, module, description, lastModifiedDate, lastModifiedBy)
VALUES('OCEANSCHEDULE_API_USER', 'OceanSchedule', 'OS User Role', '2017-10-12 00:00:00', '');

INSERT INTO Network.`Role`
(`role`, module, description, lastModifiedDate, lastModifiedBy)
VALUES('CAM_USER', 'ContainerAllocationManagement', 'CAM User Role', '2017-10-12 00:00:00', '');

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

INSERT INTO Network.ClientRole
(clientId, `role`, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt)
VALUES('AppianWay', 'NETWORK_USER', '2017-10-12 00:00:00', null, 'Admin', '2017-10-12 00:00:00');

INSERT INTO Network.ClientRole
(clientId, `role`, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt)
VALUES('AppianWaySvcs', 'NETWORK_USER', '2017-10-12 00:00:00', null, 'Admin', '2017-10-12 00:00:00');

INSERT INTO Network.ClientRole
(clientId, `role`, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt)
VALUES('CAM_APP', 'NETWORK_USER', '2017-10-12 00:00:00', null, 'Admin', '2017-10-12 00:00:00');

INSERT INTO Network.ClientRole
(clientId, `role`, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt)
VALUES('CAM_APP', 'CAM_USER', '2017-10-12 00:00:00', null, 'Admin', '2017-10-12 00:00:00');

INSERT INTO Network.ClientRole
(clientId, `role`, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt)
VALUES('oceanschedules', 'NETWORK_USER', '2017-10-12 00:00:00', null, 'Admin', '2017-10-12 00:00:00');

INSERT INTO Network.ClientRole
(clientId, `role`, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt)
VALUES('oceanschedules', 'OCEANSCHEDULE_USER', '2017-10-12 00:00:00', null, 'Admin', '2017-10-12 00:00:00');

INSERT INTO Network.ClientRole
(clientId, `role`, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt)
VALUES('odex', 'NETWORK_USER', '2017-10-12 00:00:00', null, 'Admin', '2017-10-12 00:00:00');


