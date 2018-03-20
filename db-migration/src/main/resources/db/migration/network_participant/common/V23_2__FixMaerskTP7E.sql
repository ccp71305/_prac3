-- update MAEU service id=357 (TP7 Eastbound), port order = 2

UPDATE CarrierServicePort SET
    locationId = 311896,
    countryId = 2083
WHERE serviceId = 357 AND portOrder = 2;
