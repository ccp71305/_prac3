-- Insert roles for Gography Master Management

INSERT INTO Network.`Role` (`role`, module, description, category, lastModifiedDate, lastModifiedBy, readOnly, display)
VALUES('CONTENT_MGMT_ADMIN', 'Network', 'Content Management Admin', 'INTTRA', CURRENT_TIMESTAMP, 'Admin', 0, 0);

INSERT INTO Network.`Role` (`role`, module, description, category, lastModifiedDate, lastModifiedBy, readOnly, display)
VALUES('GEO_MGMT_ADMIN', 'Network', 'Geography Management Admin', 'INTTRA', CURRENT_TIMESTAMP, 'Admin', 0, 0);


