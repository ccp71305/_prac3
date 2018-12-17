SELECT NetworkParticipantId INTO @carrier from Identifier WHERE `value` = 'SUDU';

-- reset ports for Asia - North America East Coast|ASUS 2
DELETE FROM CarrierServicePort WHERE serviceId = 1708;
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1708, 1890, 222516, 'E', 1, 0);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1708, 1890, 222370, 'E', 2, 1);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1708, 1890, 221929, 'E', 3, 4);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1708, 1890, 222100, 'E', 4, 6);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1708, 1964, 274446, 'E', 5, 8);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1708, 2075, 304030, 'E', 6, 32);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1708, 2075, 292418, 'E', 7, 35);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1708, 2075, 304214, 'E', 8, 37);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1708, 2075, 304030, 'W', 9, 5);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1708, 2000, 277511, 'W', 10, 34);


-- reset ports for Asia - North America West Coast | ASUS 1
DELETE FROM CarrierServicePort WHERE serviceId = 1710;
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1710, 1890, 222430, 'E', 1, 0);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1710, 1890, 221998, 'E', 2, 3);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1710, 1890, 221929, 'E', 3, 5);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1710, 1890, 222100, 'E', 4, 7);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1710, 1964, 274446, 'E', 5, 9);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1710, 2075, 307477, 'E', 6, 33);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1710, 2075, 294560, 'E', 7, 34);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1710, 1964, 274446, 'W', 8, 39);


-- reset ports for North Europe - Asia|NERA 1
DELETE FROM CarrierServicePort WHERE serviceId = 1752;
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1752, 1890, 221929, 'W', 1, 0);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1752, 1890, 222100, 'W', 2, 3);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1752, 1890, 222370, 'W', 3, 6);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1752, 1937, 262128, 'W', 4, 8);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1752, 2000, 277511, 'W', 5, 15);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1752, 1972, 274934, 'W', 6, 20);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1752, 1919, 257039, 'W', 7, 34);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1752, 2008, 279217, 'W', 8, 37);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1752, 1899, 226785, 'W', 9, 39);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1752, 2008, 279217, 'E', 11, 3);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1752, 1979, 275726, 'E', 12, 8);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1752, 2014, 281220, 'E', 13, 18);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1752, 1972, 274934, 'E', 14, 24);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1752, 1890, 221929, 'E', 15, 34);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1752, 1890, 222100, 'E', 16, 36);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1752, 1890, 222370, 'E', 17, 39);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1752, 1937, 262128, 'E', 18, 42);

-- new services
INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (1770, 'Asia - North America East Coast | ASUS 5', @carrier);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1770, 1937, 262128, 'W', 1, 0);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1770, 1890, 222134, 'W', 2, 1);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1770, 1890, 222516, 'W', 3, 2);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1770, 2083, 311896, 'W', 4, 7);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1770, 2040, 288557, 'W', 5, 9);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1770, 2075, 304030, 'W', 6, 33);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1770, 2075, 294560, 'W', 7, 37);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1770, 2075, 307477, 'W', 8, 40);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1770, 2075, 302842, 'W', 9, 42);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1770, 2075, 297929, 'W', 10, 43);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1770, 2000, 277511, 'E', 11, 36);

INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (1771, 'Asia - US Gulf | ASUS 4', @carrier);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1771, 1890, 221929, 'E', 1, 0);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1771, 1890, 222100, 'E', 2, 1);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1771, 1890, 222370, 'E', 3, 3);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1771, 1890, 222516, 'E', 4, 4);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1771, 1964, 274446, 'E', 5, 8);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1771, 2075, 299839, 'E', 6, 30);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1771, 2075, 297929, 'W', 8, 5);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1771, 1999, 276750, 'W', 9, 10);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1771, 2015, 281241, 'W', 10, 11);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (1771, 1964, 274446, 'W', 11, 33);

SET @carrier = NULL;