CREATE TABLE IF NOT EXISTS `Network`.`CarrierConnection_Mapping_Status` (
    `id` int(11) NOT NULL AUTO_INCREMENT,
    `legacy_status_id` int (11) NOT NULL,
    `status` varchar(64) NOT NULL,
    `displayName` varchar(128) NOT NULL,
    `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
    `lastModifiedBy` varchar(64) NULL,
    PRIMARY KEY (`id`)
    ) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `Network`.`CarrierConnection_Mapping_Status_Reason` (
    `id` int(11) NOT NULL AUTO_INCREMENT,
    `status_id`int (11) NOT NULL,
    `legacy_status_reason_id` int (11) NOT NULL,
    `reason_description` varchar(256) NOT NULL,
    `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
    `lastModifiedBy` varchar(64) NULL,
    PRIMARY KEY (`id`),
    CONSTRAINT `reason_status` FOREIGN KEY (`status_id`) REFERENCES `Network`.`CarrierConnection_Mapping_Status` (`id`)
    ) ENGINE=InnoDB;

INSERT INTO Network.CarrierConnection_Mapping_Status (legacy_status_id, status, displayName, lastModifiedDate, lastModifiedBy)
VALUES
(1, 'APPROVED', 'APPROVED', CURRENT_TIMESTAMP, 'Admin'),
(2, 'DECLINED', 'DECLINED', CURRENT_TIMESTAMP, 'Admin'),
(3, 'PENDING_APPROVAL', 'PENDING APPROVAL', CURRENT_TIMESTAMP, 'Admin'),
(4, 'PENDING_DECLINE', 'PENDING DECLINE', CURRENT_TIMESTAMP, 'Admin'),
(5, 'PENDING_ADDITIONAL_INFO', 'PENDING ADDL INFO', CURRENT_TIMESTAMP, 'Admin'),
(3, 'SUBMITTED', 'SUBMITTED', CURRENT_TIMESTAMP, 'Admin'),
(3, 'DE_MAPPED', 'DECLINED', CURRENT_TIMESTAMP, 'Admin');


INSERT INTO Network.CarrierConnection_Mapping_Status_Reason (status_id, legacy_status_reason_id, reason_description, lastModifiedDate, lastModifiedBy)
VALUES
(2, 1, 'Already Direct EDI Customer', CURRENT_TIMESTAMP, 'Admin'),
(2, 2, 'Already Using Another Portal', CURRENT_TIMESTAMP, 'Admin'),
(2, 3, 'Not An Exsisting Customer', CURRENT_TIMESTAMP, 'Admin'),
(2, 4, 'Duplicate Request/Office Already Connected', CURRENT_TIMESTAMP, 'Admin'),
(2, 5, 'No Response From Customer', CURRENT_TIMESTAMP, 'Admin'),
(2, 6, 'Customer Submitted In Error', CURRENT_TIMESTAMP, 'Admin'),
(2, 7, 'Country or Region Not Supported By Carrier', CURRENT_TIMESTAMP, 'Admin'),
(5, 8, 'Provide Government ID And Resubmit', CURRENT_TIMESTAMP, 'Admin'),
(5, 9, 'Provide Missing Address Information', CURRENT_TIMESTAMP, 'Admin'),
(5, 10, 'Address Could Not Be Verified', CURRENT_TIMESTAMP, 'Admin'),
(5, 11, 'Provide Anticipated Annual Shipment Volume', CURRENT_TIMESTAMP, 'Admin'),
(5, 12, 'Booking Number Invalid,Please Resubmit', CURRENT_TIMESTAMP, 'Admin'),
(5, 13, 'BL Reference Number Invalid,Please Resubmit', CURRENT_TIMESTAMP, 'Admin'),
(5, 14, 'Carrier Contract Number Invalid,Please Resubmit', CURRENT_TIMESTAMP, 'Admin'),
(5, 15, 'Booking Number,BL Number Or Contract Number Required', CURRENT_TIMESTAMP, 'Admin'),
(5, 16, 'Please Contact Local Carrier Office And Resubmit With Contract Number', CURRENT_TIMESTAMP, 'Admin'),
(5, 17, 'Phone Number Invalid,Please Update And Resubmit', CURRENT_TIMESTAMP, 'Admin'),
(7, 18, 'Duplicate account', CURRENT_TIMESTAMP, 'Admin'),
(7, 19, 'Company closed', CURRENT_TIMESTAMP, 'Admin'),
(7, 20, 'Company merged with another company', CURRENT_TIMESTAMP, 'Admin'),
(7, 21, 'Other reason - specify in comments', CURRENT_TIMESTAMP, 'Admin')
