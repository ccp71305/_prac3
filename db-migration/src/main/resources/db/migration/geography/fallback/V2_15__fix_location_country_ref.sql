UPDATE Location SET countryReferenceId = countryReferenceId + 319;
UPDATE Location SET subdivisionReferenceId = subdivisionReferenceId - 28251 WHERE subdivisionReferenceId IS NOT NULL;