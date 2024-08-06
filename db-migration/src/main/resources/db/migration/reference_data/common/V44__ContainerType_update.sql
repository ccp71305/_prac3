-- ION-9333
-- Inserting two new container codes.
-- Updating the existing container code of values groupCode and displayCategory.

INSERT INTO Network.ContainerType
(typeCode, groupCode, typeCategory, description, shortDescription, oogFlag, listHeight, height, listLength, `length`, listWidth, width, spareIndicator, nonStandardType, displayFlag, displayCategory, statusCode, lastModifiedDate, lastModifiedBy)
VALUES('45PW', '45PT', '3', 'Platform based container for named cargo - Carrier Carrier (Reduced Strength)', '40 High Cube Platform (45PW)', 1, '9ft 6in', 9.50, '40ft', 40, '8ft', 8, 0, '9', 1, 'Platform', 'active', CURRENT_TIMESTAMP, 'Admin');

INSERT INTO Network.ContainerType
(typeCode, groupCode, typeCategory, description, shortDescription, oogFlag, listHeight, height, listLength, `length`, listWidth, width, spareIndicator, nonStandardType, displayFlag, displayCategory, statusCode, lastModifiedDate, lastModifiedBy)
VALUES('LNRB', 'LNRT', 'Reefer', 'Thermal container mechanically refrigerated and heated', '45 Thermal Mechanical Reefer and Heated (LNRB)', 0, '9ft 6in', 9.50, '45ft', 45, '8ft 2in', 8.17, 0, '9', 1, 'Refrigerated', 'active', CURRENT_TIMESTAMP, 'Admin');


UPDATE Network.ContainerType
SET groupCode='LNRT', displayCategory='Refrigerated'
WHERE Id=2998;