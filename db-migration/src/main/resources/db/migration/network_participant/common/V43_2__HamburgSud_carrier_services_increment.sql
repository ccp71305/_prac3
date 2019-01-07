SELECT NetworkParticipantId INTO @carrier from Identifier WHERE `value` = 'SUDU';

INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (1772, 'Asia - North Europe|NERA 6', @carrier);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1772, 1890, 221212, 'W', 1, 0);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1772, 1964, 274446, 'W', 2, 2);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1772, 1964, 274589, 'W', 3, 4);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1772, 1890, 221929, 'W', 4, 6);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1772, 1890, 222100, 'W', 5, 8);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1772, 1890, 222370, 'W', 6, 10);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1772, 1890, 222516, 'W', 7, 12);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1772, 2000, 277511, 'W', 8, 16);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1772, 2008, 279217, 'W', 9, 36);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1772, 1899, 226785, 'W', 10, 38);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1772, 2021, 283121, 'W', 11, 42);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1772, 1899, 226785, 'E', 12, 49);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1772, 1919, 257039, 'E', 13, 51);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1772, 2000, 277511, 'E', 14, 57);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1772, 1890, 222100, 'E', 15, 62);


SET @carrier = NULL;