-- ION-14273
-- Adding new 'eori' configuration entry in UIConfiguration table for EORI feature flag
INSERT INTO Network.UIConfiguration (name, value, lastModifiedTimestamp) VALUES('eoriEnabled', 'true', CURRENT_TIMESTAMP);