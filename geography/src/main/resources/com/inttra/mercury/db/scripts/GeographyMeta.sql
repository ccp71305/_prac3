USE Network;

INSERT INTO `Network`.`GeographyStatusCode`
(`statusCode`, `statusCodeDef`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`)
VALUES ('Active', 'status active code', null, null, null, null),
  ('Inactive', 'status active code', null, null, null, null),
  ('Pending', 'status active code', null, null, null, null),
  ('Suspended', 'status active code', null, null, null, null);

INSERT INTO `Network`.`CountryIdentifierType`
(`countryIdentifierType`, `countryIdentifierTypeDef`, `active`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`)
VALUES ('ISOAlpha2', 'ISO Alpha 2 Code', true, '2017-03-15 00:00:00', 'admin', '2017-03-15 00:00:00', 'admin'),
  ('ISOAlpha3', 'ISO Alpha 3 Code', true, '2017-03-15 00:00:00', 'admin', '2017-03-15 00:00:00', 'admin'),
  ('ISONumericUNM49', 'ISO ISONumeric UNM49 Code', true, '2017-03-15 00:00:00', 'admin', '2017-03-15 00:00:00', 'admin');

INSERT INTO `Network`.`SubdivisionIdentifierType`
(`subdivisionIdentifierType`, `subdivisionIdentifierTypeDef`, `active`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`)
VALUES ('ISO3166_2', 'ISO Subdivision Code', '1', '2017-03-15 00:00:00', 'admin', '2017-03-15 00:00:00', 'admin');

INSERT INTO `Network`.`LocationIdentifierType`
(`locationIdentifierType`, `locationIdentifierTypeDef`, `active`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`)
-- VALUES('loc_Type', 'test data', null, null, null, null, null);
VALUES('ISO3166Alpha2', 'ISO3166Alpha2', null, null, null, null, null),
('ISO3166Alpha3', 'ISO3166Alpha3', null, null, null, null, null),
('ISO3166Alpha5', 'ISO3166Alpha5', null, null, null, null, null),
('UNLOCODE', 'UNLOCODE', null, null, null, null, null);


INSERT INTO `Network`.`Function`
(`functionCode`, `functionDef`, `active`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`)
VALUES('Port', 'Port', true, null, null, null, null),
('RailTerminal', 'Rail Terminal', true, null, null, null, null),
('RoadTerminal', 'Road Terminal', true, null, null, null, null),
('Airport', 'Airport', true, null, null, null, null),
('PostExchangeOffice', 'Post Exchange Office', true, null, null, null, null),
('MultiModalICD', 'Multi Modal ICD', true, null, null, null, null),
('FixedTransportFunctions', 'Fixed Transport Functions', true, null, null, null, null),
('BorderCrossing', 'Border Crossing', true, null, null, null, null);

INSERT INTO `Network`.`Country` (`Id`, `standardName`, `latitude`, `longitude`, `statusCode`, `statusDate`, `statusBy`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`)
VALUES (null, 'standardName', 'latitude', 'longitude', 'Active', now(), 'Admin', now(), 'Admin', now(), 'Admin');

INSERT INTO `Network`.`Subdivision` (`Id`, `countryReferenceId`, `standardName`, `latitude`, `longitude`, `statusCode`, `statusDate`, `statusBy`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`)
VALUES (null, 1, 'standardName', 'latitude', 'longitude', 'Active', now(), 'Admin', now(), 'Admin', now(), 'Admin');

