DROP TABLE IF EXISTS `Network`.`CarrierConnection_Request_ServiceModule`;
DROP TABLE IF EXISTS `Network`.`CarrierConnection_Request_DataField`;
DROP TABLE IF EXISTS `Network`.`CarrierConnection_Request`;

CREATE TABLE `Network`.`CarrierConnection_Request` (
                                                       `id` int(11) NOT NULL AUTO_INCREMENT,
                                                       `status` varchar(64) NOT NULL,
                                                       `customerNetworkParticipantId` int(11) NOT NULL,
                                                       `carrierNetworkParticipantId` int(11) NOT NULL,
                                                       `loaId` int(11) NULL,
                                                       `sendNotification` bit(1) DEFAULT b'0',
                                                       `notificationEmailAddresses` varchar(512) DEFAULT NULL,
                                                       `auditTrailId` varchar(64) NOT NULL,
                                                       `active` bit(1) DEFAULT b'1',
                                                       `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
                                                       `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
                                                       PRIMARY KEY (`id`),
                                                       KEY `idx_ccr_custnpid` (`customerNetworkParticipantId`),
                                                       KEY `idx_ccr_carrnpid` (`carrierNetworkParticipantId`),
                                                       CONSTRAINT `carrierconn_req_customer_np_fk` FOREIGN KEY (`customerNetworkParticipantId`) REFERENCES `Network`.`NetworkParticipant` (`Id`),
                                                       CONSTRAINT `carrierconn_req_carrier_np_fk` FOREIGN KEY (`carrierNetworkParticipantId`) REFERENCES `Network`.`NetworkParticipant` (`Id`),
                                                       CONSTRAINT `carrierconn_req_loaid_fk` FOREIGN KEY (`loaId`) REFERENCES `Network`.`CarrierConnection_LOAFile` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


CREATE TABLE `Network`.`CarrierConnection_Request_DataField` (
                                                                 `id` int(11) NOT NULL AUTO_INCREMENT,
                                                                 `carrierconnection_request_id` int(11) NOT NULL,
                                                                 `fieldName` varchar(128) NOT NULL,
                                                                 `customFieldId` int(11) DEFAULT NULL,
                                                                 `displayName` varchar(256) DEFAULT NULL,
                                                                 `fieldType` varchar(64) NOT NULL,
                                                                 `fieldValue`varchar(4000) NULL,
                                                                 `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
                                                                 PRIMARY KEY (`id`),
                                                                 KEY `idx_carrier_conn_req_id` (`carrierconnection_request_id`),
                                                                 CONSTRAINT `CCRD_CCR_ID_FX` FOREIGN KEY (`carrierconnection_request_id`) REFERENCES `Network`.`CarrierConnection_Request` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;



CREATE TABLE `Network`.`CarrierConnection_Request_ServiceModule` (
                                                                     `id` int(11) NOT NULL AUTO_INCREMENT,
                                                                     `carrierconnection_request_id` int(11) NOT NULL,
                                                                     `module` varchar(128) NOT NULL,
                                                                     `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
                                                                     PRIMARY KEY (`id`),
                                                                     KEY `idx_ccrs_module` (`module`),
                                                                     KEY `idx_ccrs_ccr_id` (`carrierconnection_request_id`),
                                                                     CONSTRAINT `CCRS_CCR_ID_FX` FOREIGN KEY (`carrierconnection_request_id`) REFERENCES `Network`.`CarrierConnection_Request` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;