-- Network.Optional Validation Definition

UPDATE
    Network.OptionalValidationDefinitions
SET displayValue = 'Country code required - shipper, consignee for non to order, notify party',
    description = 'Country code required - shipper, consignee for non to order, notify party'
WHERE
    module = 'ShippingInstruction'
    and originalValue = 'shipperConsigneeNotifyPartyForNonToOrderCountryCodeRequired';

UPDATE
    Network.OptionalValidationDefinitions
SET displayValue = 'Contact email required - shipper, consignee for non to order, notify party',
    description = 'Contact email required - shipper, consignee for non to order, notify party'
WHERE
    module = 'ShippingInstruction'
    and originalValue = 'shipperConsigneeNotifyPartyForNonToOrderContactEmailRequired';

INSERT INTO
    Network.OptionalValidationDefinitions (module, originalValue, displayValue, description, lastModifiedBy, lastModifiedDt, active)
VALUES
    ('ShippingInstruction', 'shipperConsigneeNotifyPartyForNonToOrderPostalCodeRequired', 'Postal code required - shipper, consignee for non to order, notify party', 'Postal code required - shipper, consignee for non to order, notify party', 'Admin', CURRENT_TIMESTAMP, 1);

