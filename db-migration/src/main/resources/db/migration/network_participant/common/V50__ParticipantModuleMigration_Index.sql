
DELIMITER $$
DROP PROCEDURE IF EXISTS SP_PMM_CREATE_INDEX_IF_NOT_EXIST $$

-- create stored procedure to create index (with check)
CREATE PROCEDURE SP_PMM_CREATE_INDEX_IF_NOT_EXIST()
BEGIN

    IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.STATISTICS WHERE INDEX_SCHEMA = 'Network' AND TABLE_NAME = 'ParticipantModuleMigration'AND INDEX_NAME = 'idx_networkparticipantid') THEN
        CREATE INDEX idx_networkparticipantid ON ParticipantModuleMigration(networkParticipantId);
    END IF;


END $$

-- execute stored procedure
CALL SP_PMM_CREATE_INDEX_IF_NOT_EXIST $$

DROP PROCEDURE IF EXISTS SP_PMM_CREATE_INDEX_IF_NOT_EXIST $$

DELIMITER ;
