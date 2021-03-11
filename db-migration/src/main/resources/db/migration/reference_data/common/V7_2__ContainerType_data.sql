
-- PDSupport ticket - PDSUPPORT-13423
INSERT INTO Network.ContainerType
(typeCode, groupCode, typeCategory, description, shortDescription, oogFlag, listHeight, height, listLength, `length`, listWidth, width, spareIndicator, nonStandardType, displayFlag, displayCategory, statusCode, lastModifiedDate, lastModifiedBy)
SELECT '44SG', '44SN', '3', 'Named Cargo - (unassigned); Reduced Strength', '40 Named Cargo (44SG)', 0, '9ft', 9, '40ft', 40, '8ft', 8, 8, '8', true, '', 'active', CURRENT_TIMESTAMP, 'Admin'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Network.ContainerType WHERE typeCode = '44SG' AND groupCode = '44SN');


-- PDSupport ticket - PDSUPPORT-15295
UPDATE Network.ContainerType SET displayFlag = 1, lastModifiedDate  = CURRENT_TIMESTAMP, lastModifiedBy = 'Admin'  WHERE typeCode = '28T9' AND groupCode = '28TG' AND displayFlag = 0;

UPDATE Network.ContainerType SET displayFlag = 1, lastModifiedDate  = CURRENT_TIMESTAMP, lastModifiedBy = 'Admin'  WHERE typeCode = '28TG' AND groupCode = '28TG' AND displayFlag = 0;

