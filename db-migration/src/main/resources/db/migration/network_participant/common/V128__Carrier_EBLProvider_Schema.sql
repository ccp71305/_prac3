-- Create table for Carrier EBL Provider Connection mappings
-- This table stores the relationship between carriers and their supported eBL providers
-- Drop tables if they exist (reverse order due to foreign key dependencies)
DROP TABLE IF EXISTS Carrier_EBLProvider_Connection;

DROP TABLE IF EXISTS EBLProvider;

-- Create EBL Provider table
CREATE TABLE EBLProvider (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(128) NOT NULL COMMENT 'eBL provider display name (e.g., WaveBL, IQAX)',
    code VARCHAR(64) NOT NULL COMMENT 'eBL provider unique code identifier',
    active BOOLEAN NOT NULL DEFAULT TRUE COMMENT 'Indicates if this eBL provider is active',
    created TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Record creation timestamp',
    lastModified TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Record last modification timestamp',
    -- Indexes for performance
    INDEX idx_ebl_provider_code (code),
    INDEX idx_ebl_provider_active (active),
    -- Ensure unique combination of name and code
    UNIQUE KEY uk_ebl_provider_name_code (name, code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'Master table for eBL providers';

-- Create Carrier EBL Provider Connection table
CREATE TABLE Carrier_EBLProvider_Connection (
    id INT PRIMARY KEY AUTO_INCREMENT,
    carrierNetworkParticipantId INT NOT NULL COMMENT 'Carrier Network Participant ID reference',
    eblProviderId INT NOT NULL COMMENT 'EBL Provider ID reference from EBLProvider table',
    active BOOLEAN NOT NULL DEFAULT TRUE COMMENT 'Indicates if this carrier-provider mapping is active',
    created TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Record creation timestamp',
    lastModified TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Record last modification timestamp',
    -- Foreign key constraints
    FOREIGN KEY (carrierNetworkParticipantId) REFERENCES NetworkParticipant(id) ON DELETE CASCADE,
    FOREIGN KEY (eblProviderId) REFERENCES EBLProvider (id) ON DELETE CASCADE,
    -- Indexes for performance
    INDEX idx_carrier_network_participant (carrierNetworkParticipantId),
    INDEX idx_active_carrier (carrierNetworkParticipantId, active),
    INDEX idx_ebl_provider_id (eblProviderId),
    -- Ensure no duplicate carrier-provider mappings
    UNIQUE KEY uk_carrier_provider (carrierNetworkParticipantId, eblProviderId)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'Stores the mapping between carriers and their supported eBL providers';