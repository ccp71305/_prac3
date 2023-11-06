ALTER TABLE Network.Module
ADD orderBy INT NOT NULL DEFAULT 99

update Network.Module set orderBy = 1 where code = 'Booking';
update Network.Module set orderBy = 2 where code = 'ContainerEvent';
update Network.Module set orderBy = 3 where code = 'ShippingInstruction';
update Network.Module set orderBy = 4 where code = 'OceanSchedule';
update Network.Module set orderBy = 5 where code = 'Network';
update Network.Module set orderBy = 6 where code = 'BillOfLading';
update Network.Module set orderBy = 7 where code = 'Shipment';
update Network.Module set orderBy = 8 where code = 'Uploads';
update Network.Module set orderBy = 9 where code = 'Registration';
update Network.Module set orderBy = 10 where code = 'Rates';
update Network.Module set orderBy = 11 where code = 'ContainerAllocationManagement';
update Network.Module set orderBy = 12 where code = 'InternalSystems';
update Network.Module set orderBy = 13 where code = 'IOT';
update Network.Module set orderBy = 14 where code = 'AIS';
update Network.Module set orderBy = 15 where code = 'VAS';