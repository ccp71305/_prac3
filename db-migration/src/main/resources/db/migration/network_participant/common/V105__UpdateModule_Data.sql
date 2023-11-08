ALTER TABLE Network.Module
    ADD COLUMN `orderBy` INT NOT NULL DEFAULT 99;

UPDATE Network.Module SET `orderBy` = 1 WHERE `code` = 'Booking';
UPDATE Network.Module SET `orderBy` = 2 WHERE `code` = 'ContainerEvent';
UPDATE Network.Module SET `orderBy` = 3 WHERE `code` = 'ShippingInstruction';
UPDATE Network.Module SET `orderBy` = 4 WHERE `code` = 'OceanSchedule';
UPDATE Network.Module SET `orderBy` = 5 WHERE `code` = 'Network';
UPDATE Network.Module SET `orderBy` = 6 WHERE `code` = 'BillOfLading';
UPDATE Network.Module SET `orderBy` = 7 WHERE `code` = 'Shipment';
UPDATE Network.Module SET `orderBy` = 8 WHERE `code` = 'Uploads';
UPDATE Network.Module SET `orderBy` = 9 WHERE `code` = 'Registration';
UPDATE Network.Module SET `orderBy` = 10 WHERE `code` = 'Rates';
UPDATE Network.Module SET `orderBy` = 11 WHERE `code` = 'ContainerAllocationManagement';
UPDATE Network.Module SET `orderBy` = 12 WHERE `code` = 'InternalSystems';
UPDATE Network.Module SET `orderBy` = 13 WHERE `code` = 'IOT';
UPDATE Network.Module SET `orderBy` = 14 WHERE `code` = 'AIS';
UPDATE Network.Module SET `orderBy` = 15 WHERE `code` = 'VAS';