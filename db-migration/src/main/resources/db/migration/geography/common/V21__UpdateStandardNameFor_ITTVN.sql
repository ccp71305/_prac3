-- StandardName for the City 'ITTVN' is invalid
-- expected value 'Tavagnasco', current value 'Tavernelle'.
-- https://jira.dev.e2open.com/jira/browse/PDSUPPORT-33939

UPDATE Location
SET standardName  = 'Tavagnasco', lastModifiedDate = CURRENT_TIMESTAMP
WHERE Id  in (
    SELECT Id FROM
        (SELECT lc.Id FROM Location lc
                               join LocationIdentifier li on lc.Id = li.locationReferenceId
         where lc.standardName = 'Tavernelle' and li.value = 'ITTVN' LIMIT 1)
            tmp
);
