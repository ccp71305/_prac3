DROP TABLE IF EXISTS Network.subscription_customization_configuration;

CREATE TABLE Network.subscription_customization_configuration (
                                                          `id` INT(11)  AUTO_INCREMENT PRIMARY KEY,
                                                          `subscriptionIdentifier` VARCHAR(255),
                                                          `module` VARCHAR(255),
                                                          `context` VARCHAR(255),
                                                          `displayName` VARCHAR(255),
                                                          `name` VARCHAR(255),
                                                          `areCarrierScacsRequired` INT,
                                                          `createdDate` datetime DEFAULT CURRENT_TIMESTAMP,
                                                          `createdBy` varchar(35) DEFAULT NULL,
                                                          `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
                                                          `lastModifiedBy` varchar(35) DEFAULT NULL
);

INSERT INTO Network.subscription_customization_configuration
(`subscriptionIdentifier`, `module`, `context`, `name`, `displayName`, `areCarrierScacsRequired`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`)
VALUES
    ('Company', 'Booking', 'requestBooking', 'transportLegCustomization', 'ZIM Transport Leg Customization', 0, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ('Company', 'Booking', 'confirmBooking', 'kuehneNagelCustomization', 'KN Customization', 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ('Company', 'Booking', 'confirmBooking', 'diageoCustomization', 'BYDIAGEO Suppress OB', 0, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ('Company', 'Booking', 'confirmBooking', 'heinekenCustomization', 'Heineken Customization', 0, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ('Company', 'Booking', 'confirmBooking', 'dariGoldCustomization', 'Darigold Customization', 0, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ('Company', 'Booking', 'confirmBooking', 'diageoOBConfirmSuppress', 'DIAGEOSAS Suppress OB', 0, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ('Company', 'Booking', 'confirmBooking', 'performTransportCustomizations', 'Bayer Transport Leg Customization', 0, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ('Company', 'Booking', 'confirmBooking', 'convertToConfirm', 'Bayer Confirm Customization', 0, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ('Company', 'Booking', 'confirmBooking', 'transportLegCustomization', 'ZIM Transport Leg Customization', 0, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ('EDIID', 'ContainerEvent', 'publishContainerEvent', 'EVGCarrierTransformer', 'EVG Carrier Transformer', 0, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ('EDIID', 'ContainerEvent', 'publishContainerEvent', 'USAIDGrossWeightTransformer', 'USA ID Gross Weight Transformer', 0, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ('EDIID', 'ContainerEvent', 'publishContainerEvent', 'WHLCStatusTransformer', 'WHLC Status Transformer', 0, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ('EDIID', 'ContainerEvent', 'publishContainerEvent', 'WWACarrierTransformer', 'WWA Carrier Transformer', 0, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');
