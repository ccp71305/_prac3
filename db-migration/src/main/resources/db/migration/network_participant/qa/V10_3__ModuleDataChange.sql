INSERT INTO `Module` (`code`,`description`,`lastModifiedDate`,`lastModifiedBy`) VALUES ('Network','moduleCode','2017-04-20 16:07:44','Admin');

UPDATE Module set rootPath = 'oceanschedules' where code = 'OceanSchedule';
UPDATE Module set rootPath = 'cam' where code = 'ContainerAllocationManagement';
UPDATE Module set rootPath = 'network' where code = 'Network';
UPDATE Module set rootPath = 'booking' where code = 'Booking';

INSERT INTO Network.Entitlement
(networkParticipantId, module, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt)
VALUES(119, 'OceanSchedule', '2017-10-01 00:00:00', null, 'Admin', '2017-10-01 00:00:00');

INSERT INTO Network.Entitlement
(networkParticipantId, module, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt)
VALUES(119, 'ContainerAllocationManagement', '2017-10-01 00:00:00', null, 'Admin', '2017-10-01 00:00:00');

INSERT INTO Network.Entitlement
(networkParticipantId, module, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt)
VALUES(119, 'Network', '2017-10-01 00:00:00', null, 'Admin', '2017-10-01 00:00:00');

INSERT INTO Network.Entitlement
(networkParticipantId, module, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt)
VALUES(119, 'Booking', '2017-10-01 00:00:00', null, 'Admin', '2017-10-01 00:00:00');

INSERT INTO Network.Entitlement
(networkParticipantId, module, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt)
VALUES(191, 'ContainerAllocationManagement', '2017-10-01 00:00:00', null, 'Admin', '2017-10-01 00:00:00');

INSERT INTO Network.Entitlement
(networkParticipantId, module, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt)
VALUES(191, 'Network', '2017-10-01 00:00:00', null, 'Admin', '2017-10-01 00:00:00');