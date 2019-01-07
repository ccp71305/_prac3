SELECT NetworkParticipantId INTO @carrier from Identifier WHERE `value` = 'MAEU';

INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (378, 'TP17 Westbound', @carrier);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (378, 2075, 304040, 'E', 1, 0);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (378, 2075, 294560, 'E', 2, 3);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (378, 2075, 307477, 'E', 3, 6);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (378, 2075, 302842, 'E', 4, 8);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (378, 2075, 297929, 'E', 5, 9);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (378, 2040, 288557, 'E', 6, 36);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (378, 1937, 262128, 'E', 7, 41);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (378, 1890, 222134, 'E', 8, 42);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (378, 1890, 222516, 'E', 9, 43);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (378, 2083, 311896, 'E', 10, 47);


SET @carrier = NULL;