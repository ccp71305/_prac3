
-- Create EBLProviderCodeType table
CREATE TABLE IF NOT EXISTS EBLProviderCodeType (
	id INT PRIMARY KEY AUTO_INCREMENT,
	name VARCHAR(128) NOT NULL UNIQUE COMMENT 'Code type name (e.g., INTTRA, DCSA)',
	createdDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Record creation timestamp',
	createdBy VARCHAR(64) DEFAULT NULL COMMENT 'Created by user',
	lastModifiedDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Record last modification timestamp',
	lastModifiedBy VARCHAR(64) DEFAULT NULL COMMENT 'Last modified by user'
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'Master table for EBL provider code types';

-- Insert initial values for EBLProviderCodeType
INSERT INTO EBLProviderCodeType (name, createdBy, lastModifiedBy) VALUES
	('INTTRA', 'admin', 'admin'),
	('DCSA', 'admin', 'admin');


-- Extend EBLProvider table to add dcsaCode, createdBy, and updatedBy columns
ALTER TABLE EBLProvider
	ADD COLUMN dcsaCode VARCHAR(64) DEFAULT NULL COMMENT 'DCSA code for the eBL provider' AFTER code,
	ADD COLUMN createdBy VARCHAR(128) DEFAULT NULL COMMENT 'Created by user' AFTER created,
	ADD COLUMN updatedBy VARCHAR(128) DEFAULT NULL COMMENT 'Last modified by user' AFTER lastModified;

-- Extend Carrier_EBLProvider_Connection to add preferredEBLProviderCodeId column
ALTER TABLE Carrier_EBLProvider_Connection
	ADD COLUMN preferredEBLProviderCodeId INT DEFAULT NULL COMMENT 'Preferred EBL Provider Code Type ID' AFTER eblProviderId,
	ADD CONSTRAINT fk_preferred_ebl_provider_code_type FOREIGN KEY (preferredEBLProviderCodeId)
		REFERENCES EBLProviderCodeType(id) ON DELETE SET NULL;
