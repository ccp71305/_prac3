
-- Network.SSO_UrlMapping definition

DROP TABLE IF EXISTS `SSO_UrlMapping`;
CREATE TABLE `SSO_UrlMapping` (
                                  `id` int NOT NULL AUTO_INCREMENT,
                                  `component` varchar(128) NOT NULL,
                                  `baseurl` varchar(256) NOT NULL,
                                  `appName` varchar(128) NOT NULL,
                                  `appNameRequired` tinyint(1) DEFAULT '0',
                                  `function` varchar(128) DEFAULT NULL,
                                  `functionRequired` tinyint(1) DEFAULT '0',
                                  `appendSlashAtEnd` tinyint(1) DEFAULT '0',
                                  `active` tinyint(1) DEFAULT '0',
                                  `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
                                  `createdBy` varchar(35) DEFAULT NULL,
                                  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
                                  `lastModifiedBy` varchar(35) DEFAULT NULL,
                                  PRIMARY KEY (`id`),
                                  UNIQUE KEY `UNQ_Comp_App_Func` (`component`,`appName`,`function`),
                                  KEY `idx_comp` (`component`)
) ENGINE=InnoDB AUTO_INCREMENT=143 DEFAULT CHARSET=utf8;
