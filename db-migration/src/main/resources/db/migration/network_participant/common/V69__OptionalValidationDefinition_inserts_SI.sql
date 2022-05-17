-- Network.Optional Validation Definition

INSERT INTO
    Network.OptionalValidationDefinitions (module, originalValue, displayValue, description, lastModifiedBy, lastModifiedDt, active)
VALUES
('ShippingInstruction', 'showManifestReferencesInRFF', 'Show manifest reference in RFF segment', 'Show manifest reference in RFF segment', 'Admin', CURRENT_TIMESTAMP, 1),
('ShippingInstruction', 'notAllowStandaloneHouseBill', 'Not allow stand alone house bill', 'Not allow stand alone house bill', 'Admin', CURRENT_TIMESTAMP, 1),
('ShippingInstruction', 'allowAdditionalHeaderText', 'Allow additional header text', 'Allow additional header text', 'Admin', CURRENT_TIMESTAMP, 1),
('ShippingInstruction', 'sendANSIPackageTypeCode', 'Send ANSI package type code', 'Send ANSI package type code', 'Admin', CURRENT_TIMESTAMP, 1),
('ShippingInstruction', 'rejectShippingInstructionTransaction', 'Reject shipping instruction transaction', 'Reject shipping instruction transaction', 'Admin', CURRENT_TIMESTAMP, 1);
