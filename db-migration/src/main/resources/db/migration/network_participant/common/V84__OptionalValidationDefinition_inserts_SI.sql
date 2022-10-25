-- Network.Optional Validation Definition

INSERT INTO
    Network.OptionalValidationDefinitions (module, originalValue, displayValue, description, lastModifiedBy, lastModifiedDt, active)
VALUES
    ('ShippingInstruction', 'ncmCodeRequired', 'NCM code required', 'NCM code required', 'Admin', CURRENT_TIMESTAMP, 1),
    ('ShippingInstruction', 'woodDeclarationTypeRequired', 'Wood Declaration required', 'Indication of Wood Declaration is required', 'Admin', CURRENT_TIMESTAMP, 1),
    ('ShippingInstruction', 'hsCodeRequired', 'HS code required', '6 digit HS code is required', 'Admin', CURRENT_TIMESTAMP, 1);
