-- Network.Optional Validation Definition

INSERT INTO
    Network.OptionalValidationDefinitions (module, originalValue, displayValue, description, lastModifiedBy, lastModifiedDt, active)
VALUES
    ('ShippingInstruction', 'shipperConsigneeNotifyPartyForNonToOrderCountryCodeRequired', 'Shipper consignee notify party for non to order country code required', 'shipper consignee notify party for non to order country code required', 'Admin', CURRENT_TIMESTAMP, 1),
    ('ShippingInstruction', 'shipperConsigneeNotifyPartyForNonToOrderContactEmailRequired', 'Shipper consignee notify party for non to order contact email required', 'Shipper consignee notify party for non to order contact email required', 'Admin', CURRENT_TIMESTAMP, 1),
