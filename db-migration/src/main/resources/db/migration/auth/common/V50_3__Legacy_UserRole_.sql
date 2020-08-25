
DROP TABLE IF EXISTS `Legacy_UserRole`;

CREATE TABLE `Legacy_UserRole` (
                        `userId` int(11) NOT NULL,
                        `inttraCompanyId` varchar(25) NOT NULL,
                        `role_id` int(11) NOT NULL,
                        `createdBy` varchar(128) DEFAULT NULL,
                        `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
                        `lastModifiedBy` varchar(128) DEFAULT NULL,
                        `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
                        CONSTRAINT `Legacy_UserRole_ibfk_role_id` FOREIGN KEY (`role_id`) REFERENCES `Legacy_Role` (`role_id`),
                        CONSTRAINT `Legacy_UserRole_ibfk_userId` FOREIGN KEY (`userId`) REFERENCES `LEGACY_USERS` (`USER_ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX `Idx_Legacy_UserRole_UserId` ON Legacy_UserRole (userId);
