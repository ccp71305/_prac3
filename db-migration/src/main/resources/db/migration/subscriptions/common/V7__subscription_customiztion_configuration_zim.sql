INSERT INTO Network.subscription_customization_configuration
(`subscriptionIdentifier`, `module`, `context`, `name`, `displayName`, `areCarrierScacsRequired`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`)
VALUES
    ('Company', 'Booking', 'requestBooking', 'mainCarriageCustomization', 'Main Carriage Customization', 0, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');