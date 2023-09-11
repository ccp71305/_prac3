-- Insert the new EBL_ACTION_USER ROLE
-- Description updates
INSERT INTO Network.`Role` (`role`, module, description, category, lastModifiedDate, lastModifiedBy, readOnly, display)
VALUES('EBL_ACTION_USER', 'BillOfLading', 'EBL User Role to initiate actions on eBL Transactions', 'CUSTOMER', CURRENT_TIMESTAMP, 'Admin', 0, 1);

UPDATE Network.`Role` SET description = 'EBL Client Role for Registration updates' WHERE `role` = 'EBL_REG';
UPDATE Network.`Role` SET description = 'EBL Client Role for Document Uploads' WHERE `role` = 'EBL_TRANSACT';