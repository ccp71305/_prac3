-- Network.Optional Validation Definition

UPDATE
    Network.OptionalValidationDefinitions (module, originalValue, displayValue, description, lastModifiedBy, lastModifiedDt, active)
SET displayValue = 'country code required - Shipper, consignee for non to order, notify party',
    description = 'country code required - Shipper, consignee for non to order, notify party'
WHERE
    module = 'ShippingInstruction'
    and originalValue = 'shipperConsigneeNotifyPartyForNonToOrderCountryCodeRequired';

UPDATE
    Network.OptionalValidationDefinitions (module, originalValue, displayValue, description, lastModifiedBy, lastModifiedDt, active)
SET displayValue = 'contact email required - Shipper, consignee for non to order, notify party',
    description = 'contact email required - Shipper, consignee for non to order, notify party'
WHERE
    module = 'ShippingInstruction'
    and originalValue = 'shipperConsigneeNotifyPartyForNonToOrderContactEmailRequired';

INSERT INTO
    Network.OptionalValidationDefinitions (module, originalValue, displayValue, description, lastModifiedBy, lastModifiedDt, active)
VALUES
    ('ShippingInstruction', 'shipperConsigneeNotifyPartyForNonToOrderPostalCodeRequired', 'postal code required - Shipper, consignee for non to order, notify party', 'postal code required - Shipper, consignee for non to order, notify party', 'Admin', CURRENT_TIMESTAMP, 1);

