-- Insert Booking
INSERT INTO Network.SSO_UrlMapping
(component, baseurl, appName, appNameRequired, `function`, functionRequired, appendSlashAtEnd, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES
('CloudBooking', 'https://booking-alpha.inttra.com', 'bk3', 0, 'view', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');
