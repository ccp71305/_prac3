INSERT ignore INTO `Role`
(`role`, module, description, lastModifiedDate, lastModifiedBy)
VALUES('BOOKING_RAC', 'Booking', 'Booking Shipper Request-Amend-Cancel', '2018-01-24 00:00:00', 'Admin');

INSERT ignore INTO `Role`
(`role`, module, description, lastModifiedDate, lastModifiedBy)
VALUES('BOOKING_CPD', 'Booking', 'Booking Carrier Confirm-Pending-Decline', '2018-01-24 00:00:00', 'Admin');

UPDATE ClientRole
SET `role`='BOOKING_RAC' WHERE `role`='BOOKING_USER';

UPDATE UserRole
SET `role`='BOOKING_RAC' WHERE `role`='BOOKING_USER';

DELETE FROM `Role` where `role` = 'BOOKING_USER';

