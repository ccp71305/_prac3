
-- Add unique key constraints to table
ALTER TABLE Network.Region ADD UNIQUE `Unique_Name_Value` (`name`, `provider`);
ALTER TABLE Network.CountryRegionMapping ADD UNIQUE `Unique_regionId_countryId` (`countryId`, `regionId`);