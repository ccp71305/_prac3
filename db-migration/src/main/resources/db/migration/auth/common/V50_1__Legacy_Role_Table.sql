
-- Network.Legacy_Role
-- This table contains the collection of legacy user roles.
CREATE TABLE `Legacy_Role` (
                     `role_id` int(11) NOT NULL,
                     `name` varchar(128) NOT NULL,
                     `description` varchar(256) DEFAULT NULL,
                     `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
                     `createdBy` varchar(35) DEFAULT NULL,
                     `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
                     `lastModifiedBy` varchar(35) DEFAULT NULL,
                      PRIMARY KEY (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
