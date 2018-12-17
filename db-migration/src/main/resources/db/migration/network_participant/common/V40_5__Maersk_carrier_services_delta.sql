SELECT NetworkParticipantId INTO @carrier from Identifier WHERE `value` = 'MAEU';

-- reset ports for TP11 Eastbound
DELETE FROM CarrierServicePort WHERE serviceId = 323;
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (323, 2060, 289942, 'E', 1, 0);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (323, 2040, 288557, 'E', 2, 3);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (323, 2075, 304040, 'E', 3, 31);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (323, 2075, 304214, 'E', 4, 35);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (323, 2075, 307477, 'E', 5, 37);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (323, 2075, 297929, 'E', 6, 40);

-- reset ports for TP11 Westbound
DELETE FROM CarrierServicePort WHERE serviceId = 363;
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (363, 2075, 304040, 'W', 1, 0);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (363, 2075, 304214, 'W', 2, 2);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (363, 2075, 307477, 'W', 3, 5);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (363, 2075, 297929, 'W', 4, 7);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (363, 2040, 288557, 'W', 5, 37);
INSERT IGNORE INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (363, 2060, 289942, 'W', 6, 41);


-- new services
INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (368, 'AE12 Eastbound', @carrier);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (368, 2042, 288728, 'E', 1, 0);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (368, 1952, 271751, 'E', 2, 1);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (368, 1940, 262544, 'E', 3, 3);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (368, 1952, 268769, 'E', 4, 5);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (368, 1907, 236025, 'E', 5, 9);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (368, 2035, 287268, 'E', 6, 11);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (368, 2014, 281220, 'E', 7, 16);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (368, 2000, 277511, 'E', 8, 26);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (368, 2083, 311896, 'E', 9, 29);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (368, 1890, 222516, 'E', 10, 33);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (368, 1890, 222100, 'E', 11, 36);

INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (369, 'AE12 Westbound', @carrier);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (369, 1964, 274446, 'W', 1, 0);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (369, 1890, 222100, 'W', 2, 3);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (369, 1890, 221929, 'W', 3, 4);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (369, 1890, 222134, 'W', 4, 7);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (369, 2040, 288557, 'W', 5, 11);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (369, 1907, 236025, 'W', 6, 23);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (369, 1945, 264776, 'W', 7, 24);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (369, 2042, 288728, 'W', 8, 29);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (369, 1952, 271751, 'W', 9, 31);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (369, 1940, 262544, 'W', 10, 33);

INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (370, 'AE20 Eastbound', @carrier);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (370, 1969, 274855, 'E', 1, 0);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (370, 1952, 268769, 'E', 2, 4);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (370, 1952, 268949, 'E', 3, 6);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (370, 1952, 268733, 'E', 4, 7);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (370, 1917, 245660, 'E', 5, 9);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (370, 1910, 236604, 'E', 6, 10);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (370, 1910, 240117, 'E', 7, 12);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (370, 1995, 276214, 'E', 8, 14);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (370, 2014, 281220, 'E', 9, 22);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (370, 2040, 288557, 'E', 10, 32);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (370, 1890, 222516, 'E', 11, 37);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (370, 1890, 222100, 'E', 12, 41);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (370, 1890, 221213, 'E', 13, 44);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (370, 1890, 222266, 'E', 14, 45);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (370, 1964, 274446, 'E', 15, 49);

INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (371, 'AE20 Westbound', @carrier);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (371, 1890, 221213, 'W', 1, 0);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (371, 1890, 222266, 'W', 2, 2);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (371, 1964, 274446, 'W', 3, 5);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (371, 1890, 221929, 'W', 4, 8);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (371, 1890, 222100, 'W', 5, 9);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (371, 1890, 221174, 'W', 6, 11);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (371, 1890, 222516, 'W', 7, 12);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (371, 2040, 288557, 'W', 8, 16);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (371, 1907, 236025, 'W', 9, 28);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (371, 1969, 274855, 'W', 10, 30);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (371, 1952, 268769, 'W', 11, 34);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (371, 1952, 268949, 'W', 12, 36);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (371, 1952, 268733, 'W', 13, 37);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (371, 1917, 245660, 'W', 14, 39);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (371, 1910, 236604, 'W', 15, 41);

INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (372, 'AE6 Eastbound', @carrier);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (372, 1863, 211076, 'E', 1, 0);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (372, 1919, 257039, 'E', 2, 3);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (372, 1917, 247609, 'E', 3, 7);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (372, 1907, 236025, 'E', 4, 16);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (372, 2040, 288557, 'E', 5, 28);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (372, 1890, 221929, 'E', 6, 35);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (372, 1890, 222100, 'E', 7, 37);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (372, 1890, 222516, 'E', 8, 41);

INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (373, 'AE6 Westbound', @carrier);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (373, 1890, 221929, 'W', 1, 0);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (373, 1890, 222100, 'W', 2, 3);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (373, 1890, 222516, 'W', 3, 6);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (373, 2000, 277511, 'W', 4, 11);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (373, 1910, 236266, 'W', 5, 26);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (373, 1863, 211076, 'W', 6, 30);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (373, 1919, 257039, 'W', 7, 33);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (373, 1917, 247609, 'W', 8, 38);

INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (374, 'AE7 Eastbound', @carrier);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (374, 1899, 228954, 'E', 1, 0);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (374, 1899, 226785, 'E', 2, 2);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (374, 1863, 211076, 'E', 3, 5);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (374, 1919, 257039, 'E', 4, 6);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (374, 1917, 247609, 'E', 5, 9);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (374, 1979, 275725, 'E', 6, 12);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (374, 2014, 281220, 'E', 7, 23);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (374, 1845, 206188, 'E', 8, 26);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (374, 1890, 222516, 'E', 9, 42);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (374, 1890, 221998, 'E', 10, 46);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (374, 1890, 221929, 'E', 11, 49);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (374, 1890, 222100, 'E', 12, 51);

INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (375, 'AE7 Westbound', @carrier);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (375, 1890, 221998, 'W', 1, 0);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (375, 1890, 221929, 'W', 2, 3);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (375, 1890, 222100, 'W', 3, 5);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (375, 1890, 222516, 'W', 4, 7);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (375, 2000, 277511, 'W', 5, 13);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (375, 1907, 236025, 'W', 6, 24);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (375, 1899, 228954, 'W', 7, 33);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (375, 1899, 226785, 'W', 8, 37);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (375, 1863, 211076, 'W', 9, 39);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (375, 1919, 258402, 'W', 10, 41);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (375, 1917, 247609, 'W', 11, 43);

INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (376, 'TP3 Eastbound', @carrier);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (376, 1890, 222100, 'E', 1, 0);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (376, 1964, 274526, 'E', 2, 2);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (376, 1964, 274446, 'E', 3, 4);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (376, 2075, 301839, 'E', 4, 14);

INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (377, 'TP3 Westbound', @carrier);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (377, 2075, 301839, 'W', 1, 0);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (377, 1964, 274446, 'W', 2, 16);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (377, 1964, 274526, 'W', 3, 18);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (377, 1890, 222100, 'W', 4, 22);

SET @carrier = NULL;