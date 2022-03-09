-- Network.Optional Validation Definition

UPDATE Network.Optionalvalidationdefinitions SET Description = 'Submitter is allowed to add booking number in Request transactions.' where OriginalValue = 'submitterBookingNumberAllowed' and module = 'Booking';
UPDATE Network.Optionalvalidationdefinitions SET Description = 'Spot rates booking is allowed.' where OriginalValue = 'spotRateBookingAllowed' and module = 'Booking';
UPDATE Network.Optionalvalidationdefinitions SET Description = 'Specific chargetypes are required.' where OriginalValue = 'specificChargeTypesRequired' and module = 'Booking';
UPDATE Network.Optionalvalidationdefinitions SET Description = 'Smart Container is allowed.' where OriginalValue = 'smartContainerAllowed' and module = 'Booking';
UPDATE Network.Optionalvalidationdefinitions SET Description = 'Contract Number or Tariff Number is required.' where OriginalValue = 'contractOrTariffNumberRequired' and module = 'Booking';
UPDATE Network.Optionalvalidationdefinitions SET Description = 'Cargo Weight is required.' where OriginalValue = 'cargoWeightRequired' and module = 'Booking';
UPDATE Network.Optionalvalidationdefinitions SET Description = 'HS Code is required.' where OriginalValue = 'hsCodeRequired' and module = 'Booking';
UPDATE Network.Optionalvalidationdefinitions SET Description = 'Empty Positioning Date is required with Ship From location.' where OriginalValue = 'emptyPositioningDateRequiredWithShipFrom' and module = 'Booking';
UPDATE Network.Optionalvalidationdefinitions SET Description = 'Full Pick-Up DateTime is required with Ship From location.' where OriginalValue = 'fullPickUpDateTimeRequiredWithShipFrom' and module = 'Booking';
UPDATE Network.Optionalvalidationdefinitions SET Description = 'Booking Office is required.' where OriginalValue = 'bookingOfficeRequired' and module = 'Booking';
UPDATE Network.Optionalvalidationdefinitions SET Description = 'Contract Party is required.' where OriginalValue = 'contractPartyRequired' and module = 'Booking';
UPDATE Network.Optionalvalidationdefinitions SET Description = 'Consistent temperature settings are required.' where OriginalValue = 'consistentTemperatureSettingsRequired' and module = 'Booking';
UPDATE Network.Optionalvalidationdefinitions SET Description = 'No decimals are allowed in temperature settings.' where OriginalValue = 'noDecimalsAllowedInTemperatureSettings' and module = 'Booking';
UPDATE Network.Optionalvalidationdefinitions SET Description = 'Emergency dangerous goods contact is required.' where OriginalValue = 'emergencyDangerousGoodsContactRequired' and module = 'Booking';
UPDATE Network.Optionalvalidationdefinitions SET Description = 'Basic Freight origin and destination charges are required.' where OriginalValue = 'basicFreightOriginAndDestinationChargesRequired' and module = 'Booking';
UPDATE Network.Optionalvalidationdefinitions SET Description = 'Departure dates must be in the future.' where OriginalValue = 'departureDatesMustBeInTheFuture' and module = 'Booking';
UPDATE Network.Optionalvalidationdefinitions SET Description = 'Transport Mode is required for Pre or On carriage legs.' where OriginalValue = 'transportModeRequiredForPreOrOnCarriageLegs' and module = 'Booking';
UPDATE Network.Optionalvalidationdefinitions SET Description = 'Dangerous goods and non-dangerous goods must not be in the same booking.' where OriginalValue = 'dangerousGoodsAndNonDangerousGoodsMustNotBeInSameBooking' and module = 'Booking';
UPDATE Network.Optionalvalidationdefinitions SET Description = 'Party address is required.' where OriginalValue = 'partyAddressRequired' and module = 'Booking';
UPDATE Network.Optionalvalidationdefinitions SET Description = 'B/L Release Office is required.' where OriginalValue = 'blReleaseOfficeRequired' and module = 'ShippingInstruction';
UPDATE Network.Optionalvalidationdefinitions SET Description = 'Door delivery address is required.' where OriginalValue = 'doorDeliveryAddressRequired' and module = 'ShippingInstruction';
UPDATE Network.Optionalvalidationdefinitions SET Description = 'Consignee Tax ID is required.' where OriginalValue = 'consigneeTaxIdRequired' and module = 'ShippingInstruction';
UPDATE Network.Optionalvalidationdefinitions SET Description = 'Consignee Contact Name and Phone are required.' where OriginalValue = 'consigneeContactNameAndPhoneRequired' and module = 'ShippingInstruction';
UPDATE Network.Optionalvalidationdefinitions SET Description = 'Notify Party Tax ID is required.' where OriginalValue = 'notifyPartyTaxIdRequired' and module = 'ShippingInstruction';
UPDATE Network.Optionalvalidationdefinitions SET Description = 'Notify Party Contact Name and Phone are required.' where OriginalValue = 'notifyPartyContactNameAndPhoneRequired' and module = 'ShippingInstruction';
UPDATE Network.Optionalvalidationdefinitions SET Description = 'Shipper Tax ID is required.' where OriginalValue = 'shipperTaxIdRequired' and module = 'ShippingInstruction';
UPDATE Network.Optionalvalidationdefinitions SET Description = 'Shipper Contact Name and Phone are required.' where OriginalValue = 'shipperContactNameAndPhoneRequired' and module = 'ShippingInstruction';
UPDATE Network.Optionalvalidationdefinitions SET Description = 'Gross Volume for every outer pack is required.' where OriginalValue = 'grossVolumeForEveryOuterPackRequired' and module = 'ShippingInstruction';
UPDATE Network.Optionalvalidationdefinitions SET Description = 'Consignee information for a non To-Order is required.' where OriginalValue = 'consigneeInfoForNonToOrderRequired' and module = 'ShippingInstruction';
UPDATE Network.Optionalvalidationdefinitions SET Description = 'Notify Party information for a To-Order is required.' where OriginalValue = 'notifyPartyInfoForToOrderRequired' and module = 'ShippingInstruction';
UPDATE Network.Optionalvalidationdefinitions SET Description = 'Maximum characters per line of cargo description.' where OriginalValue = 'maxCargoLineLength' and module = 'ShippingInstruction';
UPDATE Network.Optionalvalidationdefinitions SET Description = 'Commodity Classification code is required.' where OriginalValue = 'commodityClassificationCodeRequired' and module = 'ShippingInstruction';
UPDATE Network.Optionalvalidationdefinitions SET Description = 'Validate Container Number.' where OriginalValue = 'validContainerNumber' and module = 'ShippingInstruction';
UPDATE Network.Optionalvalidationdefinitions SET Description = 'Do not accept generic Cargo Description.' where OriginalValue = 'notAcceptGenericCargoDescription' and module = 'ShippingInstruction';
UPDATE Network.Optionalvalidationdefinitions SET Description = 'Incomplete document in the B/L Print Instructions.' where OriginalValue = 'incompleteDocument' and module = 'ShippingInstruction';

INSERT INTO
    Network.OptionalValidationDefinitions (module, originalValue, displayValue, description, lastModifiedBy, lastModifiedDt, active)
VALUES
('Booking', 'disableBookingForLocations', 'Disable Booking for locations', 'Disable Booking for locations', 'Admin', CURRENT_TIMESTAMP, 1),
('Booking', 'enableRealTimeVesselSpaceVisibility', 'Enable real time vessel space availability', 'Enable real time vessel space availability.', 'Admin', CURRENT_TIMESTAMP, 1),
('ShippingOrder', 'disableSOForLocations', 'Disable Shipping Order for locations', 'Disable Shipping Order for locations', 'Admin', CURRENT_TIMESTAMP, 1);
