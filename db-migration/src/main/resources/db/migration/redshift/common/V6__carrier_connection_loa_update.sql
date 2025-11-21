-- ION-13956 - The table carrierconnection_loafile is being imported into Redshift without the file (BLOB datatype) column.

CREATE OR REPLACE VIEW `redshiftetl`.`carrierconnection_loafile` AS
SELECT
    `id`,
    `fileName`,
    `fileSize`,
    `createdBy`,
    `createdDt`,
    `lastModifiedBy`,
    `lastModifiedDt`
FROM `Network`.`CarrierConnection_LOAFile`;