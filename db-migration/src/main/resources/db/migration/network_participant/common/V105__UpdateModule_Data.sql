ALTER TABLE `Module`
    ADD COLUMN `orderBy` INT NOT NULL DEFAULT 99;

UPDATE `Module` SET `orderBy` = 1 WHERE `code` = 'Booking';
UPDATE `Module` SET `orderBy` = 2 WHERE `code` = 'ContainerEvent';
UPDATE `Module` SET `orderBy` = 3 WHERE `code` = 'ShippingInstruction';
UPDATE `Module` SET `orderBy` = 4 WHERE `code` = 'OceanSchedule';
UPDATE `Module` SET `orderBy` = 5 WHERE `code` = 'Network';
UPDATE `Module` SET `orderBy` = 6 WHERE `code` = 'BillOfLading';
UPDATE `Module` SET `orderBy` = 7 WHERE `code` = 'Shipment';
UPDATE `Module` SET `orderBy` = 8 WHERE `code` = 'Uploads';
UPDATE `Module` SET `orderBy` = 9 WHERE `code` = 'Registration';
UPDATE `Module` SET `orderBy` = 10 WHERE `code` = 'Rates';
UPDATE `Module` SET `orderBy` = 11 WHERE `code` = 'ContainerAllocationManagement';
UPDATE `Module` SET `orderBy` = 12 WHERE `code` = 'InternalSystems';
UPDATE `Module` SET `orderBy` = 13 WHERE `code` = 'IOT';
UPDATE `Module` SET `orderBy` = 14 WHERE `code` = 'AIS';
UPDATE `Module` SET `orderBy` = 15 WHERE `code` = 'VAS';