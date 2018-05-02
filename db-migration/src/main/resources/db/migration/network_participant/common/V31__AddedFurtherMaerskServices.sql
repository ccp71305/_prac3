SELECT NetworkParticipantId INTO @carrier from Identifier WHERE `value` = 'MAEU';

INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (359, 'TP2 Eastbound', @carrier);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (359, 2000, 277511, 'E', 1, 0); 
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (359, 2083, 311896, 'E', 2, 3); 
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (359, 1890, 222134, 'E', 3, 7); 
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (359, 1890, 222516, 'E', 4, 8); 
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (359, 1890, 222100, 'E', 5, 11);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (359, 2075, 301774, 'E', 6, 24);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (359, 2075, 304539, 'E', 7, 29);

INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (360, 'TP9 Eastbound', @carrier);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (360, 1890, 221909, 'E', 1, 0); 
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (360, 1890, 222516, 'E', 2, 1); 
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (360, 1890, 221929, 'E', 3, 3); 
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (360, 1890, 222100, 'E', 4, 4); 
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (360, 1964, 274446, 'E', 5, 6); 
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (360, 1880, 217888, 'E', 6, 16);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (360, 1880, 218702, 'E', 7, 20);

INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (361, 'TP16 Eastbound', @carrier);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (361, 1937, 262128, 'E', 1, 0); 
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (361, 1890, 222516, 'E', 2, 2); 
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (361, 1890, 222100, 'E', 3, 6); 
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (361, 1964, 274446, 'E', 4, 9); 
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (361, 2075, 307477, 'E', 5, 31);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (361, 2075, 304214, 'E', 6, 34);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (361, 2075, 294560, 'E', 7, 38);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (361, 2075, 302842, 'E', 8, 40);

INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (362, 'TP8 Westbound', @carrier);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (362, 2075, 301774, 'W', 1, 0); 
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (362, 2075, 304539, 'W', 2, 3); 
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (362, 1890, 222266, 'W', 3, 17);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (362, 1890, 221998, 'W', 4, 19);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (362, 1890, 221929, 'W', 5, 22);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (362, 1964, 274446, 'W', 6, 24);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (362, 1956, 274218, 'W', 7, 28);

INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (363, 'TP11 Westbound', @carrier);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (363, 2075, 304214, 'W', 1, 0); 
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (363, 2075, 294560, 'W', 2, 2); 
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (363, 2075, 307477, 'W', 3, 4); 
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (363, 2075, 302842, 'W', 4, 7); 
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (363, 1875, 215741, 'W', 5, 8); 
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (363, 2075, 304040, 'W', 6, 12);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (363, 2040, 288557, 'W', 7, 38);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (363, 1890, 222370, 'W', 8, 44);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (363, 2070, 290992, 'W', 9, 46);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (363, 1890, 222134, 'W', 10, 48); 
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (363, 1890, 222516, 'W', 11, 49); 
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (363, 2083, 311896, 'W', 12, 52); 

INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (364, 'TP18 Westbound', @carrier);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (364, 2075, 299839, 'W', 1, 0); 
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (364, 2075, 303173, 'W', 2, 3); 
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (364, 1875, 215741, 'W', 3, 5); 
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (364, 2015, 281316, 'W', 4, 10);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (364, 2015, 281241, 'W', 5, 11);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (364, 1964, 274446, 'W', 6, 33);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (364, 1890, 221929, 'W', 7, 36);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (364, 1890, 222100, 'W', 8, 37);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (364, 1890, 222370, 'W', 9, 40);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (364, 1890, 222516, 'W', 10,41);

INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (365, 'TP15 Westbound', @carrier);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (365, 2075, 304040, 'W', 1, 0); 
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (365, 2075, 304214, 'W', 2, 2); 
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (365, 2075, 307477, 'W', 3, 4); 
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (365, 2000, 277414, 'W', 4, 35);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (365, 2040, 288557, 'W', 5, 37);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (365, 1943, 263606, 'W', 6, 39);

INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (366, 'MECL1 Eastbound', @carrier);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (366, 2075, 299839, 'E', 1, 0); 
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (366, 2075, 307477, 'E', 2, 4); 
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (366, 2075, 304214, 'E', 3, 6); 
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (366, 2075, 304040, 'E', 4, 8); 
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (366, 1910, 236266, 'E', 5, 19);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (366, 1907, 236025, 'E', 6, 25);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (366, 1900, 234486, 'E', 7, 30);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (366, 2014, 281220, 'E', 8, 33);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (366, 1845, 206188, 'E', 9, 37);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (366, 2020, 282746, 'E', 10, 40); 
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (366, 1947, 265911, 'E', 11, 43); 
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (366, 1947, 265516, 'E', 12, 45); 

INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (367, 'MECL1 Westbound', @carrier);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (367, 1845, 206188, 'W', 1, 0); 
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (367, 2020, 282746, 'W', 2, 2); 
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (367, 1947, 265911, 'W', 3, 5); 
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (367, 1947, 265516, 'W', 4, 8); 
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (367, 2014, 281220, 'W', 5, 11);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (367, 1910, 236266, 'W', 6, 21);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (367, 2075, 304040, 'W', 7, 29);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (367, 2075, 294560, 'W', 8, 32);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (367, 2075, 307477, 'W', 9, 33);
INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES (367, 2075, 299839, 'W', 10, 38); 


