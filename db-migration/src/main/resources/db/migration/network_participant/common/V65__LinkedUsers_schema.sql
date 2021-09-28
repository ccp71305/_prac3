-- Network.LinkedUsers.  Table to maintain user linkage (Inttra Users -> SSO User accounts)
CREATE TABLE `LinkedUsers` (
                               `id` int NOT NULL AUTO_INCREMENT,
                               `userId` int NOT NULL,
                               `linkedUserId` int NOT NULL,
                               `active` tinyint(1) NOT NULL DEFAULT '0',
                               `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
                               `createdBy` varchar(35) DEFAULT NULL,
                               `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
                               `lastModifiedBy` varchar(35) DEFAULT NULL,
                               PRIMARY KEY (`id`),
                               UNIQUE KEY `unq_key` (`userId`,`linkedUserId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
