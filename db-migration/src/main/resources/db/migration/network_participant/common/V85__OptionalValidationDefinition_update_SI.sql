-- Network.Optional Validation Definition

UPDATE Network.OptionalValidationDefinitions SET displayValue = 'Cargo line length max 30 char', Description = 'Allow max. 30 char for each line of cargo description.' where OriginalValue = 'maxCargoLineLength' and module = 'ShippingInstruction';
UPDATE Network.OptionalValidationDefinitions SET displayValue = 'Do not accept generic cargo description', Description = 'Do not accept generic Cargo Description.' where OriginalValue = 'notAcceptGenericCargoDescription' and module = 'ShippingInstruction';
UPDATE Network.OptionalValidationDefinitions SET displayValue = 'Provide B/L documents count', Description = 'Number of requested B/L documents must be provided.' where OriginalValue = 'incompleteDocument' and module = 'ShippingInstruction';
