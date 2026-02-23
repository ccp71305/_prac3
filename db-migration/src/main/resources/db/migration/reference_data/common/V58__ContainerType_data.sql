-- ION-14565
-- Add ISO container code 48KX, 32KL and 3MT5
-- Display Flag set to FALSE;

INSERT INTO Network.ContainerType
(typeCode, groupCode, typeCategory, description, shortDescription, oogFlag, listHeight, height, listLength, `length`, listWidth, width, spareIndicator, nonStandardType, displayFlag, displayCategory, statusCode, lastModifiedDate, lastModifiedBy)
VALUES('48KX', '48T9', 'Hybrid', 'Pressurized Gas tank Container', 'Pressurized Gas tank Container', 0, '4ft 3in', 4.25, '40ft', 40, 'N/A', null, 0, '9', 0, '', 'active', CURRENT_TIMESTAMP, 'Admin');

INSERT INTO Network.ContainerType
(typeCode, groupCode, typeCategory, description, shortDescription, oogFlag, listHeight, height, listLength, `length`, listWidth, width, spareIndicator, nonStandardType, displayFlag, displayCategory, statusCode, lastModifiedDate, lastModifiedBy)
VALUES('32KL', '42TD', 'Hybrid', 'Pressurised tank container (liquids and gases)', 'Pressurised mixed tank container', 0, '8ft 6in', 8.5, '30ft', 30, 'N/A', null, 0, '9', 0, '', 'active', CURRENT_TIMESTAMP, 'Admin');

INSERT INTO Network.ContainerType
(typeCode, groupCode, typeCategory, description, shortDescription, oogFlag, listHeight, height, listLength, `length`, listWidth, width, spareIndicator, nonStandardType, displayFlag, displayCategory, statusCode, lastModifiedDate, lastModifiedBy)
VALUES('3MT5', '42TD', 'Hybrid', 'Tank container - For dangerous liquids - Min Pressure 400 KPa', 'Pressurized Liquid tank Container', 0, '9ft', 9.0, '30ft', 30, 'N/A', null, 0, '9', 0, '', 'active', CURRENT_TIMESTAMP, 'Admin');
