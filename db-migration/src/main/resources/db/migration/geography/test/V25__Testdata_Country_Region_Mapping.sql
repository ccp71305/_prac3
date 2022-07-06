INSERT INTO Network.Region (name, provider, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES('US', 'INTTRA', CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');

-- Adding region for Paycargo
INSERT INTO Network.CountryRegionMapping (countryId, regionId, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES((SELECT Id FROM Network.Country WHERE standardName = 'UNITED STATES'), (SELECT Id FROM Network.Region WHERE name = 'US' and provider = 'INTTRA'), CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');
