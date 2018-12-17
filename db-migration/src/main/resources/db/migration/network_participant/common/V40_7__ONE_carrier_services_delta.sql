SELECT IFNULL(MAX(NetworkParticipantId), -1) INTO @carrier from Identifier WHERE `value` = 'ONEY';

INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (2148, 'MD1: Mediterranean 1', @carrier);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2148, 1890, 221998, 'W', 1, 0);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2148, 1964, 274446, 'W', 2, 2);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2148, 1890, 222100, 'W', 3, 4);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2148, 1890, 221929, 'W', 4, 5);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2148, 1890, 222134, 'W', 5, 7);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2148, 2040, 288557, 'W', 6, 12);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2148, 1907, 235981, 'W', 7, 24);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2148, 1910, 236604, 'W', 8, 30);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2148, 1910, 240117, 'W', 9, 32);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2148, 1979, 275726, 'W', 10, 35);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2148, 1952, 268733, 'W', 11, 39);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2148, 1907, 235981, 'E', 16, 12);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2148, 2040, 288557, 'E', 17, 258);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2148, 1937, 262128, 'E', 18, 35);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2148, 1890, 221998, 'E', 19, 38);

INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (2149, 'MD2: Mediterranean 2', @carrier);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2149, 1964, 274446, 'W', 1, 0);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2149, 1890, 221998, 'W', 2, 3);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2149, 1890, 221929, 'W', 3, 5);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2149, 1890, 222100, 'W', 4, 6);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2149, 2070, 290992, 'W', 5, 8);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2149, 1890, 222134, 'W', 6, 10);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2149, 2040, 288557, 'W', 7, 15);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2149, 1931, 261692, 'W', 8, 31);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2149, 1952, 268949, 'W', 9, 34);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2149, 1952, 268733, 'W', 10, 37);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2149, 1917, 245660, 'W', 11, 41);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2149, 1931, 261692, 'E', 12, 11);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2149, 2040, 288557, 'E', 13, 31);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2149, 1937, 262128, 'E', 14, 36);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2149, 1964, 274446, 'E', 15, 40);

INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (2150, 'MD3: Mediterranean 3', @carrier);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2150, 1964, 274446, 'W', 1, 0);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2150, 1890, 222100, 'W', 2, 2);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2150, 1890, 221929, 'W', 3, 4);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2150, 1890, 222134, 'W', 4, 7);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2150, 2040, 288557, 'W', 5, 12);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2150, 2035, 287261, 'W', 6, 24);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2150, 1945, 264665, 'W', 7, 27);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2150, 2067, 290585, 'W', 8, 31);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2150, 2067, 290589, 'W', 9, 34);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2150, 2067, 290294, 'W', 10, 36);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2150, 2067, 290712, 'W', 11, 41);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2150, 2035, 287261, 'E', 12, 13);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2150, 2040, 288557, 'E', 13, 26);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2150, 2070, 290992, 'E', 14, 31);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (2150, 1964, 274446, 'E', 15, 35);


SET @carrier = NULL;