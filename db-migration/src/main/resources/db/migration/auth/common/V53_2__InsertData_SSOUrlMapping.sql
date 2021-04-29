-- Insert dashboard
INSERT INTO Network.SSO_UrlMapping
(component, baseurl, appName, appNameRequired, `function`, functionRequired, appendSlashAtEnd, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES
('Dashboard', 'https://my.inttra.com', 'dashboard', 1, '', 0, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');

-- Insert OS
INSERT INTO Network.SSO_UrlMapping
(component, baseurl, appName, appNameRequired, `function`, functionRequired, appendSlashAtEnd, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES
('OceanSchedules', 'https://ship.inttra.com', 'schedules', 0, '', 0, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');

-- Insert Booking
INSERT INTO Network.SSO_UrlMapping
(component, baseurl, appName, appNameRequired, `function`, functionRequired, appendSlashAtEnd, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES
('Booking2', 'https://ship.inttra.com', 'bkact', 1, 'bkCreate', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
('Booking2', 'https://ship.inttra.com', 'bkact', 1, 'bkWorkspace', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
('CloudBooking', 'https://booking.inttra.com', 'bk3', 0, 'create', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
('CloudBooking', 'https://booking.inttra.com', 'bk3', 0, 'templates', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
('CloudBooking', 'https://booking.inttra.com', 'bk3', 0, 'search', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');


-- Insert SI
INSERT INTO Network.SSO_UrlMapping
(component, baseurl, appName, appNameRequired, `function`, functionRequired, appendSlashAtEnd, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES
('ShippingInstructions', 'https://ship.inttra.com', 'siact', 1, 'create', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
('ShippingInstructions', 'https://ship.inttra.com', 'siact', 1, 'searchSi', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
('ShippingInstructions', 'https://ship.inttra.com', 'siact', 1, 'siworkspace', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');

-- Insert BL
INSERT INTO Network.SSO_UrlMapping
(component, baseurl, appName, appNameRequired, `function`, functionRequired, appendSlashAtEnd, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES
('BL', 'https://ship.inttra.com', 'blweb', 1, 'workspace', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
('BL', 'https://ship.inttra.com', 'blweb', 1, 'search', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');

-- Insert eVGM
INSERT INTO Network.SSO_UrlMapping
(component, baseurl, appName, appNameRequired, `function`, functionRequired, appendSlashAtEnd, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES
('eVGM', 'https://ship.inttra.com', 'evgm', 0, 'create', 0, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
('eVGM', 'https://ship.inttra.com', 'evgm', 0, 'createBulk', 0, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
('eVGM', 'https://ship.inttra.com', 'evgm', 0, 'workSpace', 0, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
('eVGM', 'https://ship.inttra.com', 'evgm', 0, 'search', 0, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');

-- Insert Visbility
INSERT INTO Network.SSO_UrlMapping
(component, baseurl, appName, appNameRequired, `function`, functionRequired, appendSlashAtEnd, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES
('Visbility', 'https://visibility.inttra.com', 'track-and-trace', 1, '', 0, 1, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');

-- Insert Reports
INSERT INTO Network.SSO_UrlMapping
(component, baseurl, appName, appNameRequired, `function`, functionRequired, appendSlashAtEnd, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES
('Reports', 'https://ship.inttra.com', 'reports', 1, 'workspace', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');

-- Insert Admin-Ship
INSERT INTO Network.SSO_UrlMapping
(component, baseurl, appName, appNameRequired, `function`, functionRequired, appendSlashAtEnd, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES
('Admin-Ship', 'https://ship.inttra.com', 'admin', 1, 'adminView', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');

-- Insert MyAccount
INSERT INTO Network.SSO_UrlMapping
(component, baseurl, appName, appNameRequired, `function`, functionRequired, appendSlashAtEnd, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES
('MyAccount', 'https://myaccount.inttra.com', 'myaccount', 0, 'profile', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');

-- Insert MyAdmin
INSERT INTO Network.SSO_UrlMapping
(component, baseurl, appName, appNameRequired, `function`, functionRequired, appendSlashAtEnd, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES
('MyAdmin', 'https://myadmin.inttra.com', 'myadmin', 0, 'company-users', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
('MyAdmin', 'https://myadmin.inttra.com', 'myadmin', 0, 'api-management', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
('MyAdmin', 'https://myadmin.inttra.com', 'myadmin', 0, 'subscriptions', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
('MyAdmin', 'https://myadmin.inttra.com', 'myadmin', 0, 'company-registration-mgmt', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
('MyAdmin', 'https://myadmin.inttra.com', 'myadmin', 0, 'transaction-tracking', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
('MyAdmin', 'https://myadmin.inttra.com', 'myadmin', 0, 'manage-global-companies', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
('MyAdmin', 'https://myadmin.inttra.com', 'myadmin', 0, 'manage-aliases', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
('MyAdmin', 'https://myadmin.inttra.com', 'myadmin', 0, 'manage-custom-locations', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
('MyAdmin', 'https://myadmin.inttra.com', 'myadmin', 0, 'inttraworks', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');
