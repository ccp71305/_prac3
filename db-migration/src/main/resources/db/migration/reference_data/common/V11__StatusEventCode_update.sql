/* PD Support ticket PDSUPPORT-31405 */

UPDATE Network.StatusEventCode
SET description = 'Last Known GPS Coordinates',
    lastModifiedDateUtc = CURRENT_TIMESTAMP,
    lastModifiedBy = 'Admin'
WHERE eventCode = 'CI'
;
