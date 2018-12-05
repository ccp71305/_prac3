SELECT NetworkParticipantId INTO @carrier from Identifier WHERE `value` = 'MSCU';

-- reset ports for AMERICA
DELETE FROM CarrierServicePort WHERE serviceId = 402;
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (402, 1937, 262128, 'W', 1, 0);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (402, 1890, 222134, 'W', 2, 1);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (402, 1890, 222516, 'W', 3, 2);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (402, 2083, 311896, 'W', 4, 5);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (402, 2040, 288557, 'W', 5, 8);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (402, 2075, 304030, 'W', 6, 32);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (402, 2075, 294560, 'W', 7, 37);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (402, 2075, 307477, 'W', 8, 39);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (402, 2075, 302842, 'W', 9, 41);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (402, 2075, 297929, 'W', 10, 43);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (402, 2075, 304030, 'E', 11, 0);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (402, 2075, 294560, 'E', 12, 2);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (402, 2075, 307477, 'E', 13, 5);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (402, 2075, 302842, 'E', 14, 7);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (402, 2075, 297929, 'E', 15, 8);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (402, 2000, 277511, 'E', 16, 35);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (402, 1937, 262128, 'E', 17, 41);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (402, 1890, 222134, 'E', 18, 42);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (402, 1890, 222516, 'E', 19, 43);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (402, 2083, 311896, 'E', 20, 47);

-- new services
INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (426, 'ELEPHANT', @carrier);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (426, 2060, 289942, 'W', 1, 0);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (426, 2040, 288557, 'W', 2, 3);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (426, 2000, 277511, 'W', 3, 4);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (426, 1972, 274934, 'W', 4, 8);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (426, 2014, 281220, 'W', 5, 14);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (426, 2075, 304030, 'W', 6, 31);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (426, 2075, 304214, 'W', 7, 34);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (426, 2075, 307477, 'W', 8, 37);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (426, 2075, 297929, 'W', 9, 40);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (426, 2075, 304030, 'E', 10, 0);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (426, 2075, 304214, 'E', 11, 2);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (426, 2075, 307477, 'E', 12, 5);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (426, 2075, 297929, 'E', 13, 7);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (426, 2040, 288557, 'E', 14, 37);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (426, 2060, 289942, 'E', 15, 41);

INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (427, 'YULAN', @carrier);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (427, 1890, 222100, 'E', 1, 0);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (427, 1964, 274526, 'E', 2, 2);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (427, 1964, 274446, 'E', 3, 4);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (427, 2075, 301839, 'E', 4, 14);

SET @carrier = NULL;