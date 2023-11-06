ALTER TABLE `Module`
    ADD `orderBy` INT NOT NULL DEFAULT 99

update `Module` set `orderBy` = 1 where `code` = 'Booking';
update `Module` set `orderBy` = 2 where `code` = 'ContainerEvent';
update `Module` set `orderBy` = 3 where `code` = 'ShippingInstruction';
update `Module` set `orderBy` = 4 where `code` = 'OceanSchedule';
update `Module` set `orderBy` = 5 where `code` = 'Network';
update `Module` set `orderBy` = 6 where `code` = 'BillOfLading';
update `Module` set `orderBy` = 7 where `code` = 'Shipment';
update `Module` set `orderBy` = 8 where `code` = 'Uploads';
update `Module` set `orderBy` = 9 where `code` = 'Registration';
update `Module` set `orderBy` = 10 where `code` = 'Rates';
update `Module` set `orderBy` = 11 where `code` = 'ContainerAllocationManagement';
update `Module` set `orderBy` = 12 where `code` = 'InternalSystems';
update `Module` set `orderBy` = 13 where `code` = 'IOT';
update `Module` set `orderBy` = 14 where `code` = 'AIS';
update `Module` set `orderBy` = 15 where `code` = 'VAS';