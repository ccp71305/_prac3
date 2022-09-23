-- Network.Optional Validation Definition

INSERT INTO
    Network.OptionalValidationDefinitions (module, originalValue, displayValue, description, lastModifiedBy, lastModifiedDt, active)
VALUES
    ('ShippingInstruction', 'referenceItnRequired', 'ITN Required', 'ITN Required (POL Condition should be US)', 'Admin', CURRENT_TIMESTAMP, 1),
    ('ShippingInstruction', 'referenceRucOrDueRequired', 'DU-E or RUC Number Required', 'DU-E or RUC Number Required (POL Condition should be Brazil)', 'Admin', CURRENT_TIMESTAMP, 1);

