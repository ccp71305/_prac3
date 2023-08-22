-- Update the EBL_REG & EBL_TRANSACT - Display flag to 0

UPDATE Network.`Role` SET display = 0 WHERE `role` = 'EBL_REG';
UPDATE Network.`Role` SET display = 0 WHERE `role` = 'EBL_TRANSACT';