
-- DELETE EBL_ROLE -  To avoid any Referential constraints
DELETE FROM Network.`Role` WHERE module = 'EBillOfLading' and `role` = 'EBL_TRANSACT';

-- Update code and rootpath to BillOfLading (bl)
UPDATE Network.Module set code = 'BillOfLading', rootPath = 'bl', lastModifiedDate = CURRENT_TIMESTAMP WHERE code = 'EBillOfLading';

-- Insert the new EBL_TRANSACT ROLE
INSERT INTO Network.`Role` (`role`, module, description, category, lastModifiedDate, lastModifiedBy, readOnly, display)
VALUES('EBL_TRANSACT', 'BillOfLading', 'EBL Role for Transaction processing', 'CUSTOMER', CURRENT_TIMESTAMP, 'Admin', 0, 1);


