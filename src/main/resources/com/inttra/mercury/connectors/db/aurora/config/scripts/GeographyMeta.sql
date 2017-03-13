-- TODO: Need to configure real meta data

INSERT INTO `Network`.`CountryIdentifierType`
(`countryIdentifierType`,
`countryIdentifierTypeDef`,
`active`,
`createdDate`,
`createdBy`,
`lastModifiedDate`,
`lastModifiedBy`)
VALUES
('IsoCodes2Character',
'2 Character ISO Alpha Code',
true,
null,
null,
null,
null);

INSERT INTO `Network`.`GeographyStatusCode`
(`statusCode`,
`statusCodeDef`,
`createdDate`,
`createdBy`,
`lastModifiedDate`,
`lastModifiedBy`)
VALUES
('active',
'status is active',
null,
null,
null,
null);

INSERT INTO `Network`.`SubdivisionIdentifierType`
(`subdivisionIdentifierType`,
`subdivisionIdentifierTypeDef`,
`active`,
`createdDate`,
`createdBy`,
`lastModifiedDate`,
`lastModifiedBy`)
VALUES
('Iso31662Identifiers',
'ISO Blah Blah',
true,
null,
null,
null,
null);

INSERT INTO `Network`.`LocationIdentifierType`
(`locationIdentifierType`,
`locationIdentifierTypeDef`,
`active`,
`createdDate`,
`createdBy`,
`lastModifiedDate`,
`lastModifiedBy`)
VALUES(
'loc_Type',
'test data',
null,
null,
null,
null,
null);

INSERT INTO `Network`.`Function`
(`functionCode`,
`functionDef`,
`active`,
`createdDate`,
`createdBy`,
`lastModifiedDate`,
`lastModifiedBy`)
VALUES
('port',
'sample data',
true,
null,
null,
null,
null);
