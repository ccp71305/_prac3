-- Remove trailing and leading spaces from country name -  Hong Kong
-- https://jira.dev.e2open.com/jira/browse/DEL-4399
UPDATE Country SET standardName = TRIM(standardName)
WHERE LENGTH(standardName) > LENGTH(TRIM(standardName));

