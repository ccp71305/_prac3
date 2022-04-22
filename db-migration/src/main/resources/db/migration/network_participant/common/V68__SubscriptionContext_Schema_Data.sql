
-- Network.ModuleAttributes definition
DROP TABLE IF EXISTS `ModuleAttributes`;
CREATE TABLE `ModuleAttributes` (
                                    `id` int(11) NOT NULL AUTO_INCREMENT,
                                    `moduleCode` varchar(70) NOT NULL,
                                    `attributeName` varchar(70) NOT NULL,
                                    `attributeValue` varchar(256) NOT NULL,
                                    `active` bit(1) NOT NULL DEFAULT b'0',
                                    `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
                                    `createdBy` varchar(35) DEFAULT NULL,
                                    `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
                                    `lastModifiedBy` varchar(35) DEFAULT NULL,
                                    PRIMARY KEY (`id`),
                                    KEY `moduleCode` (`moduleCode`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

ALTER TABLE Network.ModuleAttributes ADD CONSTRAINT `ma_ibfk` FOREIGN KEY (`moduleCode`) REFERENCES Network.Module (`code`);


DROP TABLE IF EXISTS `SubscriptionContext`;
CREATE TABLE `SubscriptionContext` (
                                       `id` int(11) NOT NULL AUTO_INCREMENT,
                                       `moduleCode` varchar(70) NOT NULL,
                                       `code` varchar(70) NOT NULL,
                                       `displayName` varchar(70) NOT NULL,
                                       `active` bit NOT NULL DEFAULT 0,
                                       `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
                                       `createdBy` varchar(35) DEFAULT NULL,
                                       `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
                                       `lastModifiedBy` varchar(35) DEFAULT NULL,
                                       PRIMARY KEY (`id`),
                                       KEY `moduleCode` (`moduleCode`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

ALTER TABLE Network.SubscriptionContext ADD CONSTRAINT `sa_ibfk` FOREIGN KEY (`moduleCode`) REFERENCES Network.Module (`code`);

INSERT INTO network.moduleattributes (moduleCode, attributeName, attributeValue, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES
('Booking', 'contextMultiSelect', 'true', 1, CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, '1'),
('ContainerEvent', 'contextMultiSelect', 'false', 1, CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, '1'),
('OceanSchedule', 'contextMultiSelect', 'true', 1, CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, '1');

INSERT INTO network.subscriptioncontext (moduleCode, code, displayName, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES
('Booking', 'requestBooking', 'Request Booking', 1, CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 'admin'),
('Booking', 'confirmBooking', 'Confirm Booking', 1, CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 'admin'),
('OceanSchedule', 'publishSchedule', 'Publish Schedule', 1, CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 'admin'),
('ContainerEvent', 'publishContainerEvent', 'Publish Container Event', 1, CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 'admin'),
('ContainerEvent', 'errorReport', 'Error Report', 1, CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 'admin');