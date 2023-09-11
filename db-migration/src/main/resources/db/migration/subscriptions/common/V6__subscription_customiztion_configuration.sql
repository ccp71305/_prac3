DROP TABLE IF EXISTS Network.subscription_customization_configuration;
DROP TABLE IF EXISTS Network.Subscription_Customization_Configuration;

CREATE TABLE Network.Subscription_Customization_Configuration (
                                                          `id` INT(11)  AUTO_INCREMENT PRIMARY KEY,
                                                          `subscriptionIdentifier` VARCHAR(255),
                                                          `module` VARCHAR(255),
                                                          `context` VARCHAR(255),
                                                          `displayName` VARCHAR(255),
                                                          `name` VARCHAR(255),
                                                          `areCarrierScacsRequired` BIT,
                                                          `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
                                                          `createdBy` varchar(35) DEFAULT NULL,
                                                          `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
                                                          `lastModifiedBy` varchar(35) DEFAULT NULL
);

INSERT INTO Network.Subscription_Customization_Configuration
(`subscriptionIdentifier`, `module`, `context`, `name`, `displayName`, `areCarrierScacsRequired`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`)
VALUES
    ('INTTRACompanyId', 'Booking', 'requestBooking', 'transportLegCustomization', 'ZIM Transport Leg Customization', 0, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ('INTTRACompanyId', 'Booking', 'confirmBooking', 'kuehneNagelCustomization', 'KN Customization', 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ('INTTRACompanyId', 'Booking', 'confirmBooking', 'diageoCustomization', 'BYDIAGEO Suppress OB', 0, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ('INTTRACompanyId', 'Booking', 'confirmBooking', 'heinekenCustomization', 'Heineken Customization', 0, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ('INTTRACompanyId', 'Booking', 'confirmBooking', 'dariGoldCustomization', 'Darigold Customization', 0, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ('INTTRACompanyId', 'Booking', 'confirmBooking', 'diageoOBConfirmSuppress', 'DIAGEOSAS Suppress OB', 0, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ('INTTRACompanyId', 'Booking', 'confirmBooking', 'performTransportCustomizations', 'Bayer Transport Leg Customization', 0, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ('INTTRACompanyId', 'Booking', 'confirmBooking', 'convertToConfirm', 'Bayer Confirm Customization', 0, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ('INTTRACompanyId', 'Booking', 'confirmBooking', 'transportLegCustomization', 'ZIM Transport Leg Customization', 0, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ('EdiId', 'ContainerEvent', 'publishContainerEvent', 'EVGCarrierTransformer', 'EVG Carrier Transformer', 0, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ('EdiId', 'ContainerEvent', 'publishContainerEvent', 'USAIDGrossWeightTransformer', 'USA ID Gross Weight Transformer', 0, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ('EdiId', 'ContainerEvent', 'publishContainerEvent', 'WHLCStatusTransformer', 'WHLC Status Transformer', 0, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ('EdiId', 'ContainerEvent', 'publishContainerEvent', 'WWACarrierTransformer', 'WWA Carrier Transformer', 0, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');
