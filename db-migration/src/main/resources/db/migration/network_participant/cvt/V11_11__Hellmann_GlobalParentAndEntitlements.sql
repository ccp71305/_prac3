update NetworkParticipant set globalParentId = 200 where id in (201, 202, 203, 204, 205, 206);

INSERT INTO Network.Entitlement
(networkParticipantId, module, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt)
VALUES(200, 'ContainerAllocationManagement', '2017-10-01 00:00:00', null, 'Admin', '2017-10-01 00:00:00');

INSERT INTO Network.Entitlement
(networkParticipantId, module, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt)
VALUES(200, 'Network', '2017-10-01 00:00:00', null, 'Admin', '2017-10-01 00:00:00');

INSERT INTO Network.Entitlement
(networkParticipantId, module, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt)
VALUES(190, 'ContainerAllocationManagement', '2017-10-01 00:00:00', null, 'Admin', '2017-10-01 00:00:00');

INSERT INTO Network.Entitlement
(networkParticipantId, module, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt)
VALUES(190, 'Network', '2017-10-01 00:00:00', null, 'Admin', '2017-10-01 00:00:00');