SELECT NetworkParticipantId INTO @carrier from Identifier WHERE `value` = 'EGLV';

INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (1637, 'Japan Express Service 2(PS2)', @carrier);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1637, 0, 273001, 'X', 1, 0);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1637, 0, 273341, 'X', 2, 1);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1637, 0, 273769, 'X', 3, 2);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1637, 0, 274017, 'X', 4, 3);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1637, 0, 301774, 'X', 5, 14);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1637, 0, 304539, 'X', 6, 20);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1637, 0, 274017, 'X', 7, 33);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1637, 0, 273001, 'X', 8, 34);

INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (1638, 'North Asia - U.S.East Coast Service 2(NUE2)', @carrier);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1638, 0, 221998, 'X', 1, 0);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1638, 0, 221929, 'X', 2, 1);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1638, 0, 222100, 'X', 3, 3);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1638, 0, 274446, 'X', 4, 6);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1638, 0, 281326, 'X', 5, 24);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1638, 0, 304030, 'X', 6, 31);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1638, 0, 304214, 'X', 7, 35);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1638, 0, 307477, 'X', 8, 38);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1638, 0, 281326, 'X', 9, 44);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1638, 0, 221998, 'X', 10, 75);

SET @carrier = NULL;