-- Network.Module definition

DROP TABLE IF EXISTS `Network`.`SubModuleEntitlement`;
DROP TABLE IF EXISTS `Network`.`SubModule`;

CREATE TABLE `Network`.`SubModule` (
                                       `id` int(11) NOT NULL AUTO_INCREMENT,
                                       `module` varchar(70) NOT NULL,
                                       `submodule` varchar(70) NOT NULL ,
                                       `description` varchar(256) DEFAULT NULL,
                                       `active` tinyint(1) DEFAULT 1,
                                       `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
                                       `lastModifiedBy` varchar(35) DEFAULT NULL,
                                       PRIMARY KEY (`id`),
                                       UNIQUE KEY `idx_u_module_submodule` (`module`,`submodule`),
                                       KEY `idx_module_sub_module` (`module`,`submodule`),
                                       CONSTRAINT `module_submodule_ibfx1` FOREIGN KEY (`module`) REFERENCES `Network`.`Module` (`code`)
                                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO Network.SubModule (module, submodule, description, active, lastModifiedDate, lastModifiedBy)
VALUES('ContainerEvent', 'PremiumVisibility', 'Premium Visibility Sub module', 1, CURRENT_TIMESTAMP, 'Admin');

COMMIT;

-- Network.SubModuleEntitlement definition
CREATE TABLE `Network`.`SubModuleEntitlement` (
                                                  `id` int(11) NOT NULL AUTO_INCREMENT,
                                                  `networkParticipantId` int(11) NOT NULL,
                                                  `submoduleId` int(11) NOT NULL,
                                                  `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
                                                  `lastModifiedBy` varchar(35) DEFAULT NULL,
                                                  PRIMARY KEY (`id`),
                                                  KEY `idx_networkParticipantId` (`networkParticipantId`),
                                                  KEY `idx_submoduleId` (`submoduleId`),
                                                  CONSTRAINT `SubEntitlement_ibfk_1` FOREIGN KEY (`networkParticipantId`) REFERENCES `NetworkParticipant` (`Id`),
                                                  CONSTRAINT `SubEntitlement_ibfk_2` FOREIGN KEY (`submoduleId`) REFERENCES `SubModule` (`id`)
                                              ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;