-- Network.Optional Validation Definition

UPDATE
    Network.OptionalValidationDefinitions
SET displayValue = 'Country code required for shipper, consignee for non to order and notify party',
    description = 'Country code required for shipper, consignee for non to order and notify party'
WHERE
    module = 'ShippingInstruction'
    and originalValue = 'shipperConsigneeNotifyPartyForNonToOrderCountryCodeRequired';

UPDATE
    Network.OptionalValidationDefinitions
SET displayValue = 'Contact email required for shipper, consignee for non to order and notify party',
    description = 'Contact email required for shipper, consignee for non to order and notify party'
WHERE
    module = 'ShippingInstruction'
    and originalValue = 'shipperConsigneeNotifyPartyForNonToOrderContactEmailRequired';

INSERT INTO
    Network.OptionalValidationDefinitions (module, originalValue, displayValue, description, lastModifiedBy, lastModifiedDt, active)
VALUES
    ('ShippingInstruction', 'shipperConsigneeNotifyPartyForNonToOrderPostalCodeRequired', 'Postal code required for shipper, consignee for non to order and notify party', 'Postal code required for shipper, consignee for non to order and notify party', 'Admin', CURRENT_TIMESTAMP, 1);

