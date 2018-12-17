SELECT NetworkParticipantId INTO @carrier from Identifier WHERE `value` = 'CMDU';

 -- reset ports for Phoenician Express
DELETE FROM CarrierServicePort WHERE serviceId = 146;

INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (146, 1890, 222100, 'W', 1, 0);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (146, 1890, 221929, 'W', 2, 1);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (146, 1964, 274446, 'W', 3, 3);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (146, 1890, 222134, 'W', 4, 7);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (146, 2040, 288557, 'W', 5, 11);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (146, 1995, 276209, 'W', 6, 27);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (146, 2042, 288728, 'W', 7, 31);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (146, 1952, 271751, 'W', 8, 32);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (146, 1952, 271751, 'E', 9, 32);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (146, 1940, 262544, 'E', 10, 33);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (146, 1952, 271890, 'E', 11, 34);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (146, 2042, 288728, 'E', 12, 37);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (146, 1995, 276209, 'E', 13, 39);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (146, 1907, 236025, 'E', 14, 44);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (146, 2035, 287261, 'E', 15, 47);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (146, 2000, 277414, 'E', 16, 59);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (146, 1890, 222134, 'E', 17, 65);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (146, 1890, 222100, 'E', 18, 69);

-- reset ports for South East Asia North Europe Service
DELETE FROM CarrierServicePort WHERE serviceId = 205;

INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (205, 1943, 263606, 'W', 1, 0);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (205, 2040, 288557, 'W', 2, 1);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (205, 2000, 277414, 'W', 3, 3);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (205, 1972, 274934, 'W', 4, 6);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (205, 1969, 274895, 'W', 5, 17);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (205, 1919, 259895, 'W', 6, 25);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (205, 1919, 259895, 'E', 7, 25);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (205, 2008, 279217, 'E', 8, 26);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (205, 1863, 212830, 'E', 9, 28);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (205, 1910, 236266, 'E', 10, 32);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (205, 1943, 263606, 'E', 11, 55);

SET @carrier = NULL;