-- updating the Status Description in StatusEventCode
UPDATE Network.StatusEventCode SET description = 'Estimated Vessel Departure' WHERE eventCode = 'CP';
UPDATE Network.StatusEventCode SET description = 'Estimated Gate In' WHERE eventCode = 'CF';
UPDATE Network.StatusEventCode SET description = 'Estimated Gate Out (Full)' WHERE eventCode = 'CY';
UPDATE Network.StatusEventCode SET description = 'Estimated Vessel Load' WHERE eventCode = 'CL';
UPDATE Network.StatusEventCode SET description = 'Estimated Vessel Discharge' WHERE eventCode = 'CN';
UPDATE Network.StatusEventCode SET description = 'Estimated Return (Empty)' WHERE eventCode = 'CE';
UPDATE Network.StatusEventCode SET description = 'Estimated Gate Out (Empty)' WHERE eventCode = 'CX';
-- deleting the record for the CG
DELETE FROM Network.StatusEventCode WHERE eventCode='CG';
