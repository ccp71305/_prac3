INSERT INTO Network.ModuleAttributes
(moduleCode,attributeName,attributeValue,active,createdDate,createdBy,lastModifiedDate,lastModifiedBy)
VALUES ('WebBL','contextMultiSelect','false',1,CURRENT_TIMESTAMP,'admin',CURRENT_TIMESTAMP,'1');

INSERT INTO Network.SubscriptionContext
(moduleCode, code, displayName, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES('WebBL', 'publishWebBL', 'Publish Web BL', 1, CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 'admin');