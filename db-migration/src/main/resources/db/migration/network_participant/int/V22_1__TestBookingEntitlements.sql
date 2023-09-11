insert into Entitlement (networkParticipantId, module, effectiveStartDt, lastModifiedBy, lastModifiedDt)
select (select id from NetworkParticipant where name = 'Beluga Ocean Logistics' limit 1), 'Booking', current_timestamp(), 'Admin', current_timestamp()
from Entitlement
where not exists
(select * from Entitlement where networkParticipantId = (select id from NetworkParticipant where name = 'Beluga Ocean Logistics' and module = 'Booking'))
limit 1;


insert into Entitlement (networkParticipantId, module, effectiveStartDt, lastModifiedBy, lastModifiedDt)
select (select id from NetworkParticipant where name = 'Beluga Ocean Logistics' limit 1), 'Network', current_timestamp(), 'Admin', current_timestamp()
from Entitlement
where not exists
(select * from Entitlement where networkParticipantId = (select id from NetworkParticipant where name = 'Beluga Ocean Logistics' and module = 'Network'))
limit 1;


insert into Entitlement (networkParticipantId, module, effectiveStartDt, lastModifiedBy, lastModifiedDt)
select (select id from NetworkParticipant where name = 'Bowhead Global Shipping LTD' limit 1), 'Booking', current_timestamp(), 'Admin', current_timestamp()
from Entitlement
where not exists
(select * from Entitlement where networkParticipantId = (select id from NetworkParticipant where name = 'Bowhead Global Shipping LTD' and module = 'Booking'))
limit 1;


insert into Entitlement (networkParticipantId, module, effectiveStartDt, lastModifiedBy, lastModifiedDt)
select (select id from NetworkParticipant where name = 'Bowhead Global Shipping LTD' limit 1), 'Network', current_timestamp(), 'Admin', current_timestamp()
from Entitlement
where not exists
(select * from Entitlement where networkParticipantId = (select id from NetworkParticipant where name = 'Bowhead Global Shipping LTD' and module = 'Network'))
limit 1;


insert into Entitlement (networkParticipantId, module, effectiveStartDt, lastModifiedBy, lastModifiedDt)
select (select id from NetworkParticipant where name = 'Humpback Lines GmbH' limit 1), 'Booking', current_timestamp(), 'Admin', current_timestamp()
from Entitlement
where not exists
(select * from Entitlement where networkParticipantId = (select id from NetworkParticipant where name = 'Humpback Lines GmbH' and module = 'Booking'))
limit 1;


insert into Entitlement (networkParticipantId, module, effectiveStartDt, lastModifiedBy, lastModifiedDt)
select (select id from NetworkParticipant where name = 'Humpback Lines GmbH' limit 1), 'Network', current_timestamp(), 'Admin', current_timestamp()
from Entitlement
where not exists
(select * from Entitlement where networkParticipantId = (select id from NetworkParticipant where name = 'Humpback Lines GmbH' and module = 'Network'))
limit 1;


insert into Entitlement (networkParticipantId, module, effectiveStartDt, lastModifiedBy, lastModifiedDt)
select (select id from NetworkParticipant where name = 'Right Group (Pty) Ltd' limit 1), 'Booking', current_timestamp(), 'Admin', current_timestamp()
from Entitlement
where not exists
(select * from Entitlement where networkParticipantId = (select id from NetworkParticipant where name = 'Right Group (Pty) Ltd' and module = 'Booking'))
limit 1;


insert into Entitlement (networkParticipantId, module, effectiveStartDt, lastModifiedBy, lastModifiedDt)
select (select id from NetworkParticipant where name = 'Right Group (Pty) Ltd' limit 1), 'Network', current_timestamp(), 'Admin', current_timestamp()
from Entitlement
where not exists
(select * from Entitlement where networkParticipantId = (select id from NetworkParticipant where name = 'Right Group (Pty) Ltd' and module = 'Network'))
limit 1;


insert into Entitlement (networkParticipantId, module, effectiveStartDt, lastModifiedBy, lastModifiedDt)
select (select id from NetworkParticipant where name = 'Cormorant Inc.' limit 1), 'Booking', current_timestamp(), 'Admin', current_timestamp()
from Entitlement
where not exists
(select * from Entitlement where networkParticipantId = (select id from NetworkParticipant where name = 'Cormorant Inc.' and module = 'Booking'))
limit 1;


insert into Entitlement (networkParticipantId, module, effectiveStartDt, lastModifiedBy, lastModifiedDt)
select (select id from NetworkParticipant where name = 'Cormorant Inc.' limit 1), 'Network', current_timestamp(), 'Admin', current_timestamp()
from Entitlement
where not exists
(select * from Entitlement where networkParticipantId = (select id from NetworkParticipant where name = 'Cormorant Inc.' and module = 'Network'))
limit 1;


insert into Entitlement (networkParticipantId, module, effectiveStartDt, lastModifiedBy, lastModifiedDt)
select (select id from NetworkParticipant where name = 'Fulmar Handling LTD' limit 1), 'Booking', current_timestamp(), 'Admin', current_timestamp()
from Entitlement
where not exists
(select * from Entitlement where networkParticipantId = (select id from NetworkParticipant where name = 'Fulmar Handling LTD' and module = 'Booking'))
limit 1;


insert into Entitlement (networkParticipantId, module, effectiveStartDt, lastModifiedBy, lastModifiedDt)
select (select id from NetworkParticipant where name = 'Fulmar Handling LTD' limit 1), 'Network', current_timestamp(), 'Admin', current_timestamp()
from Entitlement
where not exists
(select * from Entitlement where networkParticipantId = (select id from NetworkParticipant where name = 'Fulmar Handling LTD' and module = 'Network'))
limit 1;


insert into Entitlement (networkParticipantId, module, effectiveStartDt, lastModifiedBy, lastModifiedDt)
select (select id from NetworkParticipant where name = 'Gannet Services' limit 1), 'Booking', current_timestamp(), 'Admin', current_timestamp()
from Entitlement
where not exists
(select * from Entitlement where networkParticipantId = (select id from NetworkParticipant where name = 'Gannet Services' and module = 'Booking'))
limit 1;


insert into Entitlement (networkParticipantId, module, effectiveStartDt, lastModifiedBy, lastModifiedDt)
select (select id from NetworkParticipant where name = 'Gannet Services' limit 1), 'Network', current_timestamp(), 'Admin', current_timestamp()
from Entitlement
where not exists
(select * from Entitlement where networkParticipantId = (select id from NetworkParticipant where name = 'Gannet Services' and module = 'Network'))
limit 1;


insert into Entitlement (networkParticipantId, module, effectiveStartDt, lastModifiedBy, lastModifiedDt)
select (select id from NetworkParticipant where name = 'Gannet Services (Miami)' limit 1), 'Booking', current_timestamp(), 'Admin', current_timestamp()
from Entitlement
where not exists
(select * from Entitlement where networkParticipantId = (select id from NetworkParticipant where name = 'Gannet Services (Miami)' and module = 'Booking'))
limit 1;


insert into Entitlement (networkParticipantId, module, effectiveStartDt, lastModifiedBy, lastModifiedDt)
select (select id from NetworkParticipant where name = 'Gannet Services (Miami)' limit 1), 'Network', current_timestamp(), 'Admin', current_timestamp()
from Entitlement
where not exists
(select * from Entitlement where networkParticipantId = (select id from NetworkParticipant where name = 'Gannet Services (Miami)' and module = 'Network'))
limit 1;


insert into Entitlement (networkParticipantId, module, effectiveStartDt, lastModifiedBy, lastModifiedDt)
select (select id from NetworkParticipant where name = 'Gannet Services (Vancouver)' limit 1), 'Booking', current_timestamp(), 'Admin', current_timestamp()
from Entitlement
where not exists
(select * from Entitlement where networkParticipantId = (select id from NetworkParticipant where name = 'Gannet Services (Vancouver)' and module = 'Booking'))
limit 1;


insert into Entitlement (networkParticipantId, module, effectiveStartDt, lastModifiedBy, lastModifiedDt)
select (select id from NetworkParticipant where name = 'Gannet Services (Vancouver)' limit 1), 'Network', current_timestamp(), 'Admin', current_timestamp()
from Entitlement
where not exists
(select * from Entitlement where networkParticipantId = (select id from NetworkParticipant where name = 'Gannet Services (Vancouver)' and module = 'Network'))
limit 1;


insert into Entitlement (networkParticipantId, module, effectiveStartDt, lastModifiedBy, lastModifiedDt)
select (select id from NetworkParticipant where name = 'Gannet Services (Panama City)' limit 1), 'Booking', current_timestamp(), 'Admin', current_timestamp()
from Entitlement
where not exists
(select * from Entitlement where networkParticipantId = (select id from NetworkParticipant where name = 'Gannet Services (Panama City)' and module = 'Booking'))
limit 1;


insert into Entitlement (networkParticipantId, module, effectiveStartDt, lastModifiedBy, lastModifiedDt)
select (select id from NetworkParticipant where name = 'Gannet Services (Panama City)' limit 1), 'Network', current_timestamp(), 'Admin', current_timestamp()
from Entitlement
where not exists
(select * from Entitlement where networkParticipantId = (select id from NetworkParticipant where name = 'Gannet Services (Panama City)' and module = 'Network'))
limit 1;


insert into Entitlement (networkParticipantId, module, effectiveStartDt, lastModifiedBy, lastModifiedDt)
select (select id from NetworkParticipant where name = 'Jaeger Freight Services' limit 1), 'Booking', current_timestamp(), 'Admin', current_timestamp()
from Entitlement
where not exists
(select * from Entitlement where networkParticipantId = (select id from NetworkParticipant where name = 'Jaeger Freight Services' and module = 'Booking'))
limit 1;


insert into Entitlement (networkParticipantId, module, effectiveStartDt, lastModifiedBy, lastModifiedDt)
select (select id from NetworkParticipant where name = 'Jaeger Freight Services' limit 1), 'Network', current_timestamp(), 'Admin', current_timestamp()
from Entitlement
where not exists
(select * from Entitlement where networkParticipantId = (select id from NetworkParticipant where name = 'Jaeger Freight Services' and module = 'Network'))
limit 1;


insert into Entitlement (networkParticipantId, module, effectiveStartDt, lastModifiedBy, lastModifiedDt)
select (select id from NetworkParticipant where name = 'Petrel Ocean Dynamics' limit 1), 'Booking', current_timestamp(), 'Admin', current_timestamp()
from Entitlement
where not exists
(select * from Entitlement where networkParticipantId = (select id from NetworkParticipant where name = 'Petrel Ocean Dynamics' and module = 'Booking'))
limit 1;


insert into Entitlement (networkParticipantId, module, effectiveStartDt, lastModifiedBy, lastModifiedDt)
select (select id from NetworkParticipant where name = 'Petrel Ocean Dynamics' limit 1), 'Network', current_timestamp(), 'Admin', current_timestamp()
from Entitlement
where not exists
(select * from Entitlement where networkParticipantId = (select id from NetworkParticipant where name = 'Petrel Ocean Dynamics' and module = 'Network'))
limit 1;


insert into Entitlement (networkParticipantId, module, effectiveStartDt, lastModifiedBy, lastModifiedDt)
select (select id from NetworkParticipant where name = 'Shearwater Specialty Forwarding' limit 1), 'Booking', current_timestamp(), 'Admin', current_timestamp()
from Entitlement
where not exists
(select * from Entitlement where networkParticipantId = (select id from NetworkParticipant where name = 'Shearwater Specialty Forwarding' and module = 'Booking'))
limit 1;


insert into Entitlement (networkParticipantId, module, effectiveStartDt, lastModifiedBy, lastModifiedDt)
select (select id from NetworkParticipant where name = 'Shearwater Specialty Forwarding' limit 1), 'Network', current_timestamp(), 'Admin', current_timestamp()
from Entitlement
where not exists
(select * from Entitlement where networkParticipantId = (select id from NetworkParticipant where name = 'Shearwater Specialty Forwarding' and module = 'Network'))
limit 1;
