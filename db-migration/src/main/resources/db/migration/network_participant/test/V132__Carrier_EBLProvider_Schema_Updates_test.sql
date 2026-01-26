-- Test data for EBLProviderCodeType, EBLProvider, and Carrier_EBLProvider_Connection
-- Insert EBLProviderCodeType test records

-- Insert EBLProvider test records
INSERT INTO EBLProvider (id, name, code, dcsaCode, active, createdBy, updatedBy) VALUES
    (1, 'WaveBL', 'WL', 'WAVE', 1, 'testuser', 'testuser'),
    (2, 'CargoX', 'CX', 'CARX', 1, 'testuser', 'testuser'),
    (3, 'essDOCS', 'ED', 'ESSD', 1, 'testuser', 'testuser'),
    (4, 'ICE Digital Trade', 'IDT', 'IDT', 1, 'testuser', 'testuser'),
    (5, 'Bolero', 'BO', 'BOLE', 1, 'testuser', 'testuser'),
    (6, 'EdoxOnline', 'EX', 'EDOX', 1, 'testuser', 'testuser'),
    (7, 'IQAX', 'IQ', 'IQAX', 1, 'testuser', 'testuser'),
    (8, 'Secro', 'SECR', 'SECR', 1, 'testuser', 'testuser'),
    (9, 'TradeGO', 'TRGO', 'TRGO', 1, 'testuser', 'testuser'),
    (10, 'Eteu', 'ETEU', 'ETEU', 1, 'testuser', 'testuser'),
    (11, 'Global Shipping Business Network', 'GSBN', 'GSBN', 1, 'testuser', 'testuser'),
    (12, 'WiseTech', 'WISE', 'WISE', 1, 'testuser', 'testuser'),
    (13, 'Global Legal Entity Identifier Foundation', 'GLEIF', 'GLEIF', 1, 'testuser', 'testuser'),
    (14, 'World Wide Web Consortium', 'W3C', 'W3C', 1, 'testuser', 'testuser'),
    (15, 'Dun and Bradstreet', 'DNB', 'DNB', 1, 'testuser', 'testuser'),
    (16, 'Federal Maritime Commission', 'FMC', 'FMC', 1, 'testuser', 'testuser'),
    (17, 'Digitial Container Shipping Association', 'DCSA', 'DCSA', 1, 'testuser', 'testuser'),
    (18, 'Mutually defined', 'ZZZ', 'ZZZ', 1, 'testuser', 'testuser'),
    (19, 'Enigio trace original', 'TRAC', 'TRAC', 1, 'testuser', 'testuser'),
    (20, 'BRITC eBL', 'BRIT', 'BRIT', 1, 'testuser', 'testuser');


-- Insert Carrier_EBLProvider_Connection test records
INSERT INTO Carrier_EBLProvider_Connection (id, carrierNetworkParticipantId, eblProviderId, preferredEBLProviderCodeId, active) VALUES
    (1, 120, 1, 1, 1),
    (2, 124, 2, 2, 1);
