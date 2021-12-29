-- Network.Optional Validation Definition

CREATE TABLE `OptionalValidationDefinitions` (
                                                 `id` int(11) NOT NULL AUTO_INCREMENT,
                                                 `module` varchar(70) NOT NULL,
                                                 `originalValue` varchar(256) NOT NULL,
                                                 `displayValue` varchar(256) NOT NULL,
                                                 `description` varchar(512) NOT NULL,
                                                 `lastModifiedBy` varchar(45) DEFAULT NULL,
                                                 `lastModifiedDt` DateTime DEFAULT CURRENT_TIMESTAMP,
                                                 `active` bit DEFAULT 1,
                                                 PRIMARY KEY (`Id`),
                                                 KEY `module` (`module`),
                                                 CONSTRAINT `OVDefinitions_FK` FOREIGN KEY (`module`) REFERENCES `Module` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;



INSERT INTO
    Network.OptionalValidationDefinitions (module, originalValue, displayValue, description, lastModifiedBy, lastModifiedDt, active)
VALUES
('Booking', 'submitterBookingNumberAllowed', 'Submitter booking number allowed (SMBN)', 'Submitter is allowed to add booking number in Request transactions.', 'Admin', CURRENT_TIMESTAMP, 1),
('Booking', 'spotRateBookingAllowed', 'Spot rates booking allowed', 'Spot rates booking is allowed.', 'Admin', CURRENT_TIMESTAMP, 1),
('Booking', 'specificChargeTypesRequired', 'Specific chargetypes required', 'Specific chargetypes is required.', 'Admin', CURRENT_TIMESTAMP, 1),
('Booking', 'smartContainerAllowed', 'Smart container allowed', 'Smart container is allowed.', 'Admin', CURRENT_TIMESTAMP, 1),
('Booking', 'contractOrTariffNumberRequired', 'ContractNumber Or TariffNumber required', 'ContractNumber Or TariffNumber is required.', 'Admin', CURRENT_TIMESTAMP, 1),
('Booking', 'cargoWeightRequired', 'Cargo Weight Required', 'Cargo Weight is Required.', 'Admin', CURRENT_TIMESTAMP, 1),
('Booking', 'hsCodeRequired', 'HS Code required', 'HS Code is required.', 'Admin', CURRENT_TIMESTAMP, 1),
('Booking', 'emptyPositioningDateRequiredWithShipFrom', 'EmptyPositioningDate required with ShipFrom', 'EmptyPositioningDate is required with ShipFrom location.', 'Admin', CURRENT_TIMESTAMP, 1),
('Booking', 'fullPickUpDateTimeRequiredWithShipFrom', 'FullPickUpDateTime required with ShipFrom', 'FullPickUpDateTime is required with ShipFrom location.', 'Admin', CURRENT_TIMESTAMP, 1),
('Booking', 'bookingOfficeRequired', 'Booking Office required', 'Booking Office is required.', 'Admin', CURRENT_TIMESTAMP, 1),
('Booking', 'contractPartyRequired', 'Contract party required', 'Contract party is required.', 'Admin', CURRENT_TIMESTAMP, 1),
('Booking', 'consistentTemperatureSettingsRequired', 'Consistent temperature settings required', 'Consistent temperature settings is required.', 'Admin', CURRENT_TIMESTAMP, 1),
('Booking', 'noDecimalsAllowedInTemperatureSettings', 'No decimals allowed in temperature settings', 'No decimals allowed in temperature settings.', 'Admin', CURRENT_TIMESTAMP, 1),
('Booking', 'emergencyDangerousGoodsContactRequired', 'Emergency dangerous goods contact required', 'Emergency dangerous goods contact is required.', 'Admin', CURRENT_TIMESTAMP, 1),
('Booking', 'basicFreightOriginAndDestinationChargesRequired', 'Basicfreight origin and destination charges required', 'Basicfreight origin and destination charges is required', 'Admin', CURRENT_TIMESTAMP, 1),
('Booking', 'departureDatesMustBeInTheFuture', 'Departure dates must be in the future', 'Departure dates must be in the future', 'Admin', CURRENT_TIMESTAMP, 1),
('Booking', 'transportModeRequiredForPreOrOnCarriageLegs', 'TransportMode required for pre or oncarriage legs', 'TransportMode required for pre or oncarriage legs', 'Admin', CURRENT_TIMESTAMP, 1),
('Booking', 'dangerousGoodsAndNonDangerousGoodsMustNotBeInSameBooking', 'Dangerous goods and non-dangerous goods must not be in same booking', 'Dangerous goods and non-dangerous goods must not be in same booking', 'Admin', CURRENT_TIMESTAMP, 1),
('Booking', 'partyAddressRequired', 'Party address required', 'Party address is required', 'Admin', CURRENT_TIMESTAMP, 1),
('ShippingInstruction', 'blReleaseOfficeRequired', 'BLReleaseOffice required', 'BLReleaseOffice required', 'Admin', CURRENT_TIMESTAMP, 1),
('ShippingInstruction', 'doorDeliveryAddressRequired', 'Door delivery address required', 'Door delivery address is required', 'Admin', CURRENT_TIMESTAMP, 1),
('ShippingInstruction', 'consigneeTaxIdRequired', 'Consignee taxId required', 'Consignee taxId is required', 'Admin', CURRENT_TIMESTAMP, 1),
('ShippingInstruction', 'consigneeContactNameAndPhoneRequired', 'Consignee contact name and phone required', 'Consignee contact name and phone is required', 'Admin', CURRENT_TIMESTAMP, 1),
('ShippingInstruction', 'notifyPartyTaxIdRequired', 'Notify party TaxId required', 'Notify party TaxId required', 'Admin', CURRENT_TIMESTAMP, 1),
('ShippingInstruction', 'notifyPartyContactNameAndPhoneRequired', 'Notify party contact name and phone required', 'Notify party contact name and phone required', 'Admin', CURRENT_TIMESTAMP, 1),
('ShippingInstruction', 'shipperTaxIdRequired', 'Shipper TaxId required', 'Shipper TaxId required', 'Admin', CURRENT_TIMESTAMP, 1),
('ShippingInstruction', 'shipperContactNameAndPhoneRequired', 'Shipper contact name and phone required', 'Shipper contact name and phone required', 'Admin', CURRENT_TIMESTAMP, 1),
('ShippingInstruction', 'grossVolumeForEveryOuterPackRequired', 'Gross volume for every outer pack required', 'Gross volume for every outer pack required', 'Admin', CURRENT_TIMESTAMP, 1),
('ShippingInstruction', 'consigneeInfoForNonToOrderRequired', 'Consignee info for non to order required', 'Consignee info for non to order required', 'Admin', CURRENT_TIMESTAMP, 1),
('ShippingInstruction', 'notifyPartyInfoForToOrderRequired', 'Notify party info for to order required', 'Notify party info for to order required', 'Admin', CURRENT_TIMESTAMP, 1),
('ShippingInstruction', 'maxCargoLineLength', 'Max cargo line length', 'Max cargo line length', 'Admin', CURRENT_TIMESTAMP, 1),
('ShippingInstruction', 'commodityClassificationCodeRequired', 'Commodity classification code required', 'Commodity classification code required', 'Admin', CURRENT_TIMESTAMP, 1),
('ShippingInstruction', 'validContainerNumber', 'Validate container number', 'Validate container number', 'Admin', CURRENT_TIMESTAMP, 1),
('ShippingInstruction', 'notAcceptGenericCargoDescription', 'Not accept generic cargo description', 'Not accept generic cargo description', 'Admin', CURRENT_TIMESTAMP, 1),
('ShippingInstruction', 'incompleteDocument', 'Incomplete document', 'Incomplete document', 'Admin', CURRENT_TIMESTAMP, 1);