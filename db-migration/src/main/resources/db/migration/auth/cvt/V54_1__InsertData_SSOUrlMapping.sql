-- TRUNCATE existing entries
TRUNCATE TABLE Network.SSO_UrlMapping;
-- Insert dashboard
INSERT INTO Network.SSO_UrlMapping
(component, baseurl, appName, appNameRequired, `function`, functionRequired, appendSlashAtEnd, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES
('Dashboard', 'https://my-test.inttra.com', 'dashboard', 1, '', 0, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');

-- Insert OS
INSERT INTO Network.SSO_UrlMapping
(component, baseurl, appName, appNameRequired, `function`, functionRequired, appendSlashAtEnd, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES
('OceanSchedules', 'https://test.inttra.com', 'schedules', 0, '', 0, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');

-- Insert Booking
INSERT INTO Network.SSO_UrlMapping
(component, baseurl, appName, appNameRequired, `function`, functionRequired, appendSlashAtEnd, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES
('Booking2', 'https://test.inttra.com', 'bkact', 1, 'bkCreate', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
('Booking2', 'https://test.inttra.com', 'bkact', 1, 'bkWorkspace', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
('CloudBooking', 'https://booking-test.inttra.com', 'bk3', 0, 'create', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
('CloudBooking', 'https://booking-test.inttra.com', 'bk3', 0, 'templates', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
('CloudBooking', 'https://booking-test.inttra.com', 'bk3', 0, 'search', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');


-- Insert SI
INSERT INTO Network.SSO_UrlMapping
(component, baseurl, appName, appNameRequired, `function`, functionRequired, appendSlashAtEnd, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES
('ShippingInstructions', 'https://test.inttra.com', 'siact', 1, 'create', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
('ShippingInstructions', 'https://test.inttra.com', 'siact', 1, 'searchSi', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
('ShippingInstructions', 'https://test.inttra.com', 'siact', 1, 'siworkspace', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');

-- Insert BL
INSERT INTO Network.SSO_UrlMapping
(component, baseurl, appName, appNameRequired, `function`, functionRequired, appendSlashAtEnd, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES
('BL', 'https://test.inttra.com', 'blweb', 1, 'workspace', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
('BL', 'https://test.inttra.com', 'blweb', 1, 'search', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');

-- Insert eVGM
INSERT INTO Network.SSO_UrlMapping
(component, baseurl, appName, appNameRequired, `function`, functionRequired, appendSlashAtEnd, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES
('eVGM', 'https://test.inttra.com', 'evgm', 0, 'create', 0, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
('eVGM', 'https://test.inttra.com', 'evgm', 0, 'createBulk', 0, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
('eVGM', 'https://test.inttra.com', 'evgm', 0, 'workSpace', 0, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
('eVGM', 'https://test.inttra.com', 'evgm', 0, 'search', 0, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');

-- Insert Visbility
INSERT INTO Network.SSO_UrlMapping
(component, baseurl, appName, appNameRequired, `function`, functionRequired, appendSlashAtEnd, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES
('Visbility', 'https://visibility-test.inttra.com', 'track-and-trace', 1, '', 0, 1, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');

-- Insert Reports
INSERT INTO Network.SSO_UrlMapping
(component, baseurl, appName, appNameRequired, `function`, functionRequired, appendSlashAtEnd, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES
('Reports', 'https://test.inttra.com', 'reports', 1, 'workspace', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');

-- Insert Admin-Ship
INSERT INTO Network.SSO_UrlMapping
(component, baseurl, appName, appNameRequired, `function`, functionRequired, appendSlashAtEnd, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES
('Admin-Ship', 'https://test.inttra.com', 'admin', 1, 'adminView', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');

-- Insert MyAccount
INSERT INTO Network.SSO_UrlMapping
(component, baseurl, appName, appNameRequired, `function`, functionRequired, appendSlashAtEnd, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES
('MyAccount', 'https://myaccount-test.inttra.com', 'myaccount', 0, 'profile', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');

-- Insert MyAdmin
INSERT INTO Network.SSO_UrlMapping
(component, baseurl, appName, appNameRequired, `function`, functionRequired, appendSlashAtEnd, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES
('MyAdmin', 'https://myadmin-test.inttra.com', 'myadmin', 0, 'company-users', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
('MyAdmin', 'https://myadmin-test.inttra.com', 'myadmin', 0, 'api-management', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
('MyAdmin', 'https://myadmin-test.inttra.com', 'myadmin', 0, 'subscriptions', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
('MyAdmin', 'https://myadmin-test.inttra.com', 'myadmin', 0, 'company-registration-mgmt', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
('MyAdmin', 'https://myadmin-test.inttra.com', 'myadmin', 0, 'transaction-tracking', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
('MyAdmin', 'https://myadmin-test.inttra.com', 'myadmin', 0, 'manage-global-companies', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
('MyAdmin', 'https://myadmin-test.inttra.com', 'myadmin', 0, 'manage-aliases', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
('MyAdmin', 'https://myadmin-test.inttra.com', 'myadmin', 0, 'manage-custom-locations', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
('MyAdmin', 'https://myadmin-test.inttra.com', 'myadmin', 0, 'inttraworks', 1, 0, 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');
