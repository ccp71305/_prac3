/* PD Support ticket PDSUPPORT-31405 */

INSERT INTO Network.PackageType(standardName, shortName, description, edifactCode, x12Code, xmlCode, statusCode, lastModifiedDate, lastModifiedBy)
SELECT 'Bin', 'Bin', 'Bin', 'BI', 'BIN', null, 'active', CURRENT_TIMESTAMP, 'Admin' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM Network.PackageType WHERE standardName = 'Bin');
