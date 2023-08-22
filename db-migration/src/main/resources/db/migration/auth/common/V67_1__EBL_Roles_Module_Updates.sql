-- Update the EBL_REG & EBL_TRANSACT - Display flag to 0

UPDATE Network.`Role` SET display = 0, description = 'EBL Role for Registration updates' WHERE `role` = 'EBL_REG';
UPDATE Network.`Role` SET display = 0, description = 'EBL Role for Document Uploads' WHERE `role` = 'EBL_TRANSACT';