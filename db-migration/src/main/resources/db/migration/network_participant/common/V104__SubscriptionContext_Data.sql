INSERT INTO Network.SubscriptionContext
(moduleCode, code, displayName, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES('Network', 'companyInfoChangeNotification', 'Company Info Change Notification', 1, CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 'admin');

INSERT INTO Network.ModuleAttributes
(moduleCode,attributeName,attributeValue,active,createdDate,createdBy,lastModifiedDate,lastModifiedBy)
VALUES ('Network','contextMultiSelect','false',1,CURRENT_TIMESTAMP,'admin',CURRENT_TIMESTAMP,'1');