SELECT NetworkParticipantId INTO @carrier from Identifier WHERE `value` = 'APLU';

INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (1308, 'AW1 - China AW Loop 1', @carrier);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1308, 1890, 221998, 'E', 1, 0);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1308, 1890, 221929, 'E', 2, 3);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1308, 1890, 222100, 'E', 3, 5);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1308, 1964, 274446, 'E', 4, 6);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1308, 2075, 304030, 'E', 5, 31);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1308, 2075, 304030, 'W', 6, 31);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1308, 2075, 304214, 'W', 7, 35);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1308, 2075, 307477, 'W', 8, 38);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1308, 1890, 221998, 'W', 9, 76);

INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (1309, 'EXX - Eagle Express X', @carrier);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1309, 1956, 274218, 'E', 1, 0);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1309, 1964, 274446, 'E', 2, 2);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1309, 1890, 221929, 'E', 3, 4);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1309, 1890, 222100, 'E', 4, 5);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1309, 2075, 301839, 'E', 5, 18);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1309, 2075, 301839, 'W', 6, 18);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1309, 2075, 296439, 'W', 7, 26);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1309, 1956, 274218, 'W', 8, 34);

INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (1310, 'SC3 - South China Loop 3', @carrier);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1310, 1890, 222370, 'E', 1, 0);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1310, 1890, 221909, 'E', 2, 2);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1310, 1937, 262128, 'E', 3, 3);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1310, 1890, 222516, 'E', 4, 5);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1310, 2075, 301774, 'E', 5, 18);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1310, 2075, 301774, 'W', 6, 0);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1310, 1890, 221909, 'W', 7, 19);

SET @carrier = NULL;