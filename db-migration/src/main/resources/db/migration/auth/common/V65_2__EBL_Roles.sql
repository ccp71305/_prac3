-- Insert User Role.

INSERT INTO Network.`Role` (`role`, module, description, category, lastModifiedDate, lastModifiedBy, readOnly, display)
VALUES('EBL_REG', 'Network', 'EBL Role for Registration updates', 'CUSTOMER', CURRENT_TIMESTAMP, 'Admin', 0, 1);

INSERT INTO Network.`Role` (`role`, module, description, category, lastModifiedDate, lastModifiedBy, readOnly, display)
VALUES('EBL_TRANSACT', 'EBillOfLading', 'EBL Role for Transaction processing', 'CUSTOMER', CURRENT_TIMESTAMP, 'Admin', 0, 1);


