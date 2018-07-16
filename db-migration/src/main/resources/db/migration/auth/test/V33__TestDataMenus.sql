INSERT INTO Network.UserRole
(userId, inttraCompanyId, `role`, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt)
VALUES(100000, '1000', 'BOOKING_RAC', '2017-10-12 00:00:00', NULL, 'Admin', '2017-10-12 00:00:00.000');

INSERT INTO Network.ParticipantModuleMigration
(Id, networkParticipantId, module, migrated, lastModifiedDate, lastModifiedBy, migratedDate)
VALUES(1, 119, 'Booking', 1, '2018-06-06 20:14:59', NULL, NULL);

