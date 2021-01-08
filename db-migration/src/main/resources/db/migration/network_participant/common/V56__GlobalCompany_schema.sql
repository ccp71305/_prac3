DROP TABLE IF EXISTS `GlobalCompany`;

CREATE TABLE `GlobalCompany` (
    `id` int(11) NOT NULL AUTO_INCREMENT,
    `globalCompanyName` varchar(35) NOT NULL UNIQUE,
    `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
    `lastModifiedBy` varchar(35) DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=100000;
