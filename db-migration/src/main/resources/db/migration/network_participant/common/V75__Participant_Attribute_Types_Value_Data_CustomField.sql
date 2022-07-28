
-- Add Unique Key Constraint to ParticipantAttributeType table.
ALTER TABLE Network.`ParticipantAttributeTypes` ADD CONSTRAINT ParticipantAttributeType_Ukc UNIQUE (attributeType);

-- Add new entry for Carrier Connections Excluded Countries
INSERT INTO Network.`ParticipantAttributeTypes` (attributeType, description, createdDate, createdBy, lastModifiedDate, lastModifiedBy) VALUES('CARRIER_CONNECTION_RULE_CUSTOM_FIELD', 'Custom Fields for carrier connection rules', CURRENT_TIMESTAMP, 'ADMIN', CURRENT_TIMESTAMP, 'ADMIN');