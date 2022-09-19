
-- modify column constraint
ALTER TABLE Network.ConnectionRule_DataField MODIFY displayName VARCHAR(256) NULL;

-- add new column
ALTER TABLE Network.ConnectionRule_DataField ADD COLUMN customFieldId INT(11) AFTER fieldName;