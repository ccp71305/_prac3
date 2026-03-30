ALTER TABLE Network.CommercialEntity RENAME COLUMN enterpriseId TO enterpriseCode;

ALTER TABLE Network.CommercialEntity DROP INDEX idx_enterpriseId, ADD INDEX idx_enterpriseCode (enterpriseCode);