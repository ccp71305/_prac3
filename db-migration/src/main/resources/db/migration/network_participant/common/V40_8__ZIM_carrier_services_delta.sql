SELECT NetworkParticipantId INTO @carrier from Identifier WHERE `value` = 'ZIMU';

INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (677, 'Zim Big Apple (ZBA)', @carrier);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (677, 1890, 222516, 'E', 1, 0);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (677, 1890, 222370, 'E', 2, 1);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (677, 1890, 221929, 'E', 3, 4);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (677, 1890, 222100, 'E', 4, 5);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (677, 1964, 274446, 'E', 5, 8);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (677, 2015, 281326, 'E', 6, 27);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (677, 2075, 304030, 'E', 7, 33);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (677, 2075, 292418, 'W', 8, 36);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (677, 2075, 304214, 'W', 9, 39);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (677, 2075, 304030, 'W', 10, 42);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (677, 2014, 281220, 'W', 11, 62);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (677, 1972, 274934, 'W', 12, 68);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (677, 2000, 277511, 'W', 13, 73);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (677, 1890, 222516, 'W', 14, 77);

INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (678, 'Zim New Frontier (ZNF)', @carrier);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (678, 2060, 289942, 'W', 1, 0);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (678, 2040, 288557, 'W', 2, 5);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (678, 2000, 277511, 'W', 3, 6);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (678, 1972, 274934, 'W', 4, 11);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (678, 2014, 281220, 'W', 5, 16);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (678, 2075, 304030, 'E', 6, 34);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (678, 2075, 304214, 'E', 7, 37);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (678, 2075, 307477, 'E', 8, 40);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (678, 2075, 297929, 'E', 9, 42);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (678, 2040, 288557, 'E', 10, 74);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (678, 2060, 289942, 'E', 11, 77);

INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (679, 'Zim Sunny Atlantic Express (ZSA)', @carrier);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (679, 1890, 222370, 'E', 1, 0);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (679, 2070, 290992, 'E', 2, 2);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (679, 1890, 222516, 'E', 3, 3);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (679, 1890, 222100, 'E', 4, 7);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (679, 1964, 274446, 'E', 5, 10);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (679, 2015, 281326, 'E', 6, 30);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (679, 2015, 281274, 'E', 7, 31);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (679, 2075, 307477, 'W', 8, 35);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (679, 2075, 304214, 'W', 9, 39);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (679, 2075, 294560, 'W', 10, 42);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (679, 2075, 302842, 'W', 11, 44);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (679, 2040, 288557, 'W', 12, 71);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (679, 1890, 222370, 'W', 13, 77);

SET @carrier = NULL;