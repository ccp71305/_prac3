-- Update the subdivision for FRPEP as 'Gard'.
UPDATE Location L
JOIN LocationIdentifier LI on L.Id = LI.locationReferenceId
SET L.subdivisionReferenceId  = (select Id from Subdivision WHERE countryReferenceId  = 1917 AND standardName = 'Gard' LIMIT 1)
WHERE L.countryReferenceId  = 1917 AND LI.value  = 'FRPEP';
