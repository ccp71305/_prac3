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
-- VALUES('loc_Type', 'test data', null, null, null, null, null);
VALUES('ISO3166Alpha2', 'ISO3166Alpha2', null, null, null, null, null),
('ISO3166Alpha3', 'ISO3166Alpha3', null, null, null, null, null),
('ISO3166Alpha5', 'ISO3166Alpha5', null, null, null, null, null);


INSERT INTO `Network`.`Function`
(`functionCode`, `functionDef`, `active`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`)
VALUES('unknown', 'unknown', true, null, null, null, null),
('port', 'port', true, null, null, null, null),
('railTerminal', 'railTerminal', true, null, null, null, null),
('roadTerminal', 'roadTerminal', true, null, null, null, null),
('airport', 'airport', true, null, null, null, null),
('postExchangeOffice', 'postExchangeOffice', true, null, null, null, null),
('multiModalICD', 'multiModalICD', true, null, null, null, null),
('fixedTransportFunctions', 'fixedTransportFunctions', true, null, null, null, null),
('borderCrossing', 'borderCrossing', true, null, null, null, null);
