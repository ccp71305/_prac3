
-- Test data for Carrier Connections Rules

INSERT INTO
    Network.ParticipantAttributes (networkParticipantId, name, value, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES
       (120, 'CARRIER_CONNECTION_RULE_EXCLUDED_COUNTRY', '2075', b'1', CURRENT_TIMESTAMP, 'TestAdmin', CURRENT_TIMESTAMP, 'TestAdmin'),
       (120, 'CARRIER_CONNECTION_RULE_CUSTOM_FIELD', 'F01|CUSTOM_FIELD_001', b'1', CURRENT_TIMESTAMP, 'TestAdmin', CURRENT_TIMESTAMP, 'TestAdmin'),
       (120, 'CARRIER_CONNECTION_RULE_CUSTOM_FIELD', 'F02|CUSTOM_FIELD_002', b'1', CURRENT_TIMESTAMP, 'TestAdmin', CURRENT_TIMESTAMP, 'TestAdmin'),
       (120, 'ENABLE_CONNECTION_RULES', 'TRUE', b'1', CURRENT_TIMESTAMP, 'TestAdmin', CURRENT_TIMESTAMP, 'TestAdmin'),
       (120, 'ENABLE_CONNECTION_RULES_AUDIT', '725b89ee-2492-11ed-861d-0242ac120002', b'1', CURRENT_TIMESTAMP, 'TestAdmin', CURRENT_TIMESTAMP, 'TestAdmin'),
       (120, 'REQUIRES_LOA', 'TRUE', b'1', CURRENT_TIMESTAMP, 'TestAdmin', CURRENT_TIMESTAMP, 'TestAdmin'),
       (120, 'REQUIRES_LOA_AUDIT', '8b4508d6-2492-11ed-861d-0242ac120002', b'1', CURRENT_TIMESTAMP, 'TestAdmin', CURRENT_TIMESTAMP, 'TestAdmin');

