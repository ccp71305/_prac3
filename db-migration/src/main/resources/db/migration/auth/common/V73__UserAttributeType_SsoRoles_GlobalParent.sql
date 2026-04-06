INSERT IGNORE INTO `UserAttributeType` (`code`,`description`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`)
VALUES ('sso_roles', 'Blume SSO role list for assertion mapping', CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');

INSERT IGNORE INTO `UserAttributeType` (`code`,`description`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`)
VALUES ('global_parent_company_id', 'Resolved global parent inttra company id for SAML organization mapping', CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');
