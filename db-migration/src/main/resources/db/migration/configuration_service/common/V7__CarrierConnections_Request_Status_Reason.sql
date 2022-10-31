-- Network.CarrierConnection_Request_Status_Reason definition

CREATE TABLE IF NOT EXISTS `CarrierConnection_Request_Status_Reason` (
    `id` int(11) NOT NULL AUTO_INCREMENT,
    `carrierconnection_request_id` int(11) NOT NULL,
    `reason_id` int(11) NOT NULL,
    `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_ccrsr_ccr_id` (`carrierconnection_request_id`),
    KEY `idx_ccrsr_msr_id` (`reason_id`),
    CONSTRAINT `CCRSR_CCR_ID_FX` FOREIGN KEY (`carrierconnection_request_id`) REFERENCES `CarrierConnection_Request` (`id`),
    CONSTRAINT `CCRSR_MSR_ID_FX` FOREIGN KEY (`reason_id`) REFERENCES `CarrierConnection_Mapping_Status_Reason` (`id`)
    ) ENGINE=InnoDB;