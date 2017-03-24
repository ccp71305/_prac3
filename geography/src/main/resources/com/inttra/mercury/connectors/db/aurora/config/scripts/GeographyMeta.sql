USE Network;

INSERT INTO `Network`.`GeographyStatusCode`
(`statusCode`, `statusCodeDef`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`)
VALUES ('active', 'status active code', null, null, null, null);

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
VALUES('loc_Type', 'test data', null, null, null, null, null);

INSERT INTO `Network`.`Function`
(`functionCode`, `functionDef`, `active`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`)
VALUES('port', 'sample data', true, null, null, null, null);
