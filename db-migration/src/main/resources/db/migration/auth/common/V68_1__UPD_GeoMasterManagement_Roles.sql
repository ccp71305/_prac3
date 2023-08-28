-- DELETE OLD ROLES

DELETE FROM UserRole  WHERE `role` IN ('CONTENT_MGMT_ADMIN', 'GEO_MGMT_ADMIN' );

DELETE FROM Network.`Role` WHERE `role` = 'CONTENT_MGMT_ADMIN';
DELETE FROM Network.`Role` WHERE `role` = 'GEO_MGMT_ADMIN';

INSERT INTO Network.`Role` (`role`, module, description, category, lastModifiedDate, lastModifiedBy, readOnly, display)
VALUES('CONTENT_MANAGER', 'Network', 'Content Manager', 'INTTRA', CURRENT_TIMESTAMP, 'Admin', 0, 0);


