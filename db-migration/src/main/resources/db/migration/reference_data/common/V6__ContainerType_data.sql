
/* PD Support ticket - PD-3855 */
INSERT INTO Network.ContainerType
(typeCode, groupCode, typeCategory, description, shortDescription, oogFlag, listHeight, height, listLength, `length`, listWidth, width, spareIndicator, nonStandardType, displayFlag, displayCategory, statusCode, lastModifiedDate, lastModifiedBy)
SELECT '10G1', '10GP', '3', 'Unventilated GP Passive vents at upper part of cargo space', '10 General Purpose (10G1)', 0, '8ft', 8, '10ft', 10, '8ft', 8, 0, '9', true, '', 'active', CURRENT_TIMESTAMP, 'Admin'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Network.ContainerType WHERE typeCode = '10G1' AND groupCode = '10GP');

INSERT INTO Network.ContainerType
(typeCode, groupCode, typeCategory, description, shortDescription, oogFlag, listHeight, height, listLength, `length`, listWidth, width, spareIndicator, nonStandardType, displayFlag, displayCategory, statusCode, lastModifiedDate, lastModifiedBy)
SELECT '4FG1', '4FGP', '3', 'General Purpose', '4F General Purpose (4FG1)', 0, '9ft 6in', 9.5, '40ft', 40, '40ft', 40, 0, '9', true, '', 'active', CURRENT_TIMESTAMP, 'Admin'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Network.ContainerType WHERE typeCode = '4FG1' AND groupCode = '4FGP');



/* PD Support ticket - PD-6930 */

INSERT INTO Network.ContainerType
(typeCode, groupCode, typeCategory, description, shortDescription, oogFlag, listHeight, height, listLength, `length`, listWidth, width, spareIndicator, nonStandardType, displayFlag, displayCategory, statusCode, lastModifiedDate, lastModifiedBy)
SELECT '26P3', '26PC', '3', 'Platform (container): Folding complete end structure', '20 Platform (26P3)', 1, '9ft 6in', 9.5, '20ft', 20, '8ft', 8, 0, '9', true, '', 'active', CURRENT_TIMESTAMP, 'Admin'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Network.ContainerType WHERE typeCode = '26P3' AND groupCode = '26PC');

INSERT INTO Network.ContainerType
(typeCode, groupCode, typeCategory, description, shortDescription, oogFlag, listHeight, height, listLength, `length`, listWidth, width, spareIndicator, nonStandardType, displayFlag, displayCategory, statusCode, lastModifiedDate, lastModifiedBy)
SELECT '45GB', '45GP', '3', 'General purpose container Without ventilation: Passive vents at upper part of cargo space (Reduced Strength)', '40 GP without Ventilation (45GB)', 0, '9ft 6in', 9.5, '40ft', 40, '40ft', 40, 0, '9', true, '', 'active', CURRENT_TIMESTAMP, 'Admin'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Network.ContainerType WHERE typeCode = '45GB' AND groupCode = '45GP');


UPDATE Network.ContainerType SET displayFlag = 1, lastModifiedDate  = CURRENT_TIMESTAMP, lastModifiedBy = 'Admin'  WHERE typeCode = 'L5U1' AND groupCode = 'L5UT' AND displayFlag = 0;

INSERT INTO Network.ContainerType
(typeCode, groupCode, typeCategory, description, shortDescription, oogFlag, listHeight, height, listLength, `length`, listWidth, width, spareIndicator, nonStandardType, displayFlag, displayCategory, statusCode, lastModifiedDate, lastModifiedBy)
SELECT 'MLG1', 'MLGP', '3', 'General purpose container Without ventilation: Passive vents at upper part of cargo space', '48 GP without Ventilation (MLG1)', 0, '8ft 6in', 8.5, '48ft', 48, '8.4ft', 8.33, 1, '9', true, '', 'active', CURRENT_TIMESTAMP, 'Admin'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Network.ContainerType WHERE typeCode = 'MLG1' AND groupCode = 'MLGP');





