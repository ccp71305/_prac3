--
-- Carriers
--

insert into NetworkParticipant (name, name1,  registered, headquarter, globalParentId, status, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
select 'Beluga Ocean Logistics', 'Beluga Ocean Logistics', 1, 0, null, 'Active', current_timestamp, 'Admin', current_timestamp, 'Admin'
from NetworkParticipant
where not exists
(select * from NetworkParticipant where name = 'Beluga Ocean Logistics')
limit 1;

insert into Identifier (NetworkParticipantId, type, effectiveFrom, value, lastModifiedDate, lastModifiedBy)
select (select id from NetworkParticipant where name = 'Beluga Ocean Logistics'), 'inttraCompanyId', current_timestamp, '888999', current_timestamp, 'Admin'
from Identifier
where not exists
(select * from Identifier where type = 'inttraCompanyId' and value = '888999')
limit 1;

insert into Identifier (NetworkParticipantId, type, effectiveFrom, value, lastModifiedDate, lastModifiedBy)
select (select id from NetworkParticipant where name = 'Beluga Ocean Logistics'), 'scacCode', current_timestamp, '0BEL', current_timestamp, 'Admin'
from Identifier
where not exists
(select * from Identifier where type = 'scacCode' and value = '0BEL')
limit 1;

--

insert into NetworkParticipant (name, name1,  registered, headquarter, globalParentId, status, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
select 'Bowhead Global Shipping LTD', 'Bowhead Global Shipping LTD', 1, 0, null, 'Active', current_timestamp, 'Admin', current_timestamp, 'Admin'
from NetworkParticipant
where not exists
(select * from NetworkParticipant where name = 'Bowhead Global Shipping LTD')
limit 1;

insert into Identifier (NetworkParticipantId, type, effectiveFrom, value, lastModifiedDate, lastModifiedBy)
select (select id from NetworkParticipant where name = 'Bowhead Global Shipping LTD'), 'inttraCompanyId', current_timestamp, '888998', current_timestamp, 'Admin'
from Identifier
where not exists
(select * from Identifier where type = 'inttraCompanyId' and value = '888998')
limit 1;

insert into Identifier (NetworkParticipantId, type, effectiveFrom, value, lastModifiedDate, lastModifiedBy)
select (select id from NetworkParticipant where name = 'Bowhead Global Shipping LTD'), 'scacCode', current_timestamp, '0BOW', current_timestamp, 'Admin'
from Identifier
where not exists
(select * from Identifier where type = 'scacCode' and value = '0BOW')
limit 1;

--

insert into NetworkParticipant (name, name1,  registered, headquarter, globalParentId, status, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
select 'Humpback Lines GmbH', 'Humpback Lines GmbH', 1, 0, null, 'Active', current_timestamp, 'Admin', current_timestamp, 'Admin'
from NetworkParticipant
where not exists
(select * from NetworkParticipant where name = 'Humpback Lines GmbH')
limit 1;

insert into Identifier (NetworkParticipantId, type, effectiveFrom, value, lastModifiedDate, lastModifiedBy)
select (select id from NetworkParticipant where name = 'Humpback Lines GmbH'), 'inttraCompanyId', current_timestamp, '888997', current_timestamp, 'Admin'
from Identifier
where not exists
(select * from Identifier where type = 'inttraCompanyId' and value = '888997')
limit 1;

insert into Identifier (NetworkParticipantId, type, effectiveFrom, value, lastModifiedDate, lastModifiedBy)
select (select id from NetworkParticipant where name = 'Humpback Lines GmbH'), 'scacCode', current_timestamp, '0HUM', current_timestamp, 'Admin'
from Identifier
where not exists
(select * from Identifier where type = 'scacCode' and value = '0HUM')
limit 1;

--

insert into NetworkParticipant (name, name1,  registered, headquarter, globalParentId, status, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
select 'Right Group (Pty) Ltd', 'Right Group (Pty) Ltd', 1, 0, null, 'Active', current_timestamp, 'Admin', current_timestamp, 'Admin'
from NetworkParticipant
where not exists
(select * from NetworkParticipant where name = 'Right Group (Pty) Ltd')
limit 1;

insert into Identifier (NetworkParticipantId, type, effectiveFrom, value, lastModifiedDate, lastModifiedBy)
select (select id from NetworkParticipant where name = 'Right Group (Pty) Ltd'), 'inttraCompanyId', current_timestamp, '888996', current_timestamp, 'Admin'
from Identifier
where not exists
(select * from Identifier where type = 'inttraCompanyId' and value = '888996')
limit 1;

insert into Identifier (NetworkParticipantId, type, effectiveFrom, value, lastModifiedDate, lastModifiedBy)
select (select id from NetworkParticipant where name = 'Right Group (Pty) Ltd'), 'scacCode', current_timestamp, '0RIG', current_timestamp, 'Admin'
from Identifier
where not exists
(select * from Identifier where type = 'scacCode' and value = '0RIG')
limit 1;

--

--
-- Shippers/Forwarders/Bookers/Submitters
--

insert into NetworkParticipant (name, name1,  registered, headquarter, globalParentId, status, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
select 'Cormorant Inc.', 'Coromrant Inc.', 1, 0, null, 'Active', current_timestamp, 'Admin', current_timestamp, 'Admin'
from NetworkParticipant
where not exists
(select * from NetworkParticipant where name = 'Cormorant Inc.')
limit 1;

insert into Identifier (NetworkParticipantId, type, effectiveFrom, value, lastModifiedDate, lastModifiedBy)
select (select id from NetworkParticipant where name = 'Cormorant Inc.'), 'inttraCompanyId', current_timestamp, '999999', current_timestamp, 'Admin'
from Identifier
where not exists
(select * from Identifier where type = 'inttraCompanyId' and value = '999999')
limit 1;

insert into ParticipantAlias (ownertype, ownerid, alias, reftype, refid, prime, active, lastmodifieddate, lastmodifiedby)
select 'PARTICIPANT', (select id from NetworkParticipant where name = 'INTTRA' limit 1), 'Cormorant', 'PARTICIPANT', (select id from NetworkParticipant where name = 'Cormorant Inc.' limit 1), 1, 1, current_timestamp, 'Admin'
from ParticipantAlias
where not exists
(select * from ParticipantAlias where alias = 'Cormorant' and ownerid = (select id from NetworkParticipant where name = 'INTTRA' limit 1))
limit 1;

insert into ParticipantAlias (ownertype, ownerid, alias, reftype, refid, prime, active, lastmodifieddate, lastmodifiedby)
select 'PARTICIPANT', (select id from NetworkParticipant where name = 'Cormorant Inc.' limit 1), 'Cormorant', 'PARTICIPANT', (select id from NetworkParticipant where name = 'Cormorant Inc.' limit 1), 1, 1, current_timestamp, 'Admin'
from ParticipantAlias
where not exists
(select * from ParticipantAlias where alias = 'Cormorant' and ownerid = (select id from NetworkParticipant where name = 'Cormorant Inc.' limit 1))
limit 1;

insert into ParticipantAlias (ownertype, ownerid, alias, reftype, refid, prime, active, lastmodifieddate, lastmodifiedby)
select 'PARTICIPANT', (select id from NetworkParticipant where name = 'Cormorant Inc.' limit 1), 'Beluga', 'PARTICIPANT', (select id from NetworkParticipant where name = 'Beluga Ocean Logistics' limit 1), 1, 1, current_timestamp, 'Admin'
from ParticipantAlias
where not exists
(select * from ParticipantAlias where alias = 'Beluga' and ownerId = (select id from NetworkParticipant where name = 'Cormorant Inc.' limit 1))
limit 1;

insert into ParticipantAlias (ownertype, ownerid, alias, reftype, refid, prime, active, lastmodifieddate, lastmodifiedby)
select 'PARTICIPANT', (select id from NetworkParticipant where name = 'Cormorant Inc.' limit 1), 'Bowhead', 'PARTICIPANT', (select id from NetworkParticipant where name = 'Bowhead Global Shipping LTD' limit 1), 1, 1, current_timestamp, 'Admin'
from ParticipantAlias
where not exists
(select * from ParticipantAlias where alias = 'Bowhead' and ownerId = (select id from NetworkParticipant where name = 'Cormorant Inc.' limit 1))
limit 1;

insert into ParticipantAlias (ownertype, ownerid, alias, reftype, refid, prime, active, lastmodifieddate, lastmodifiedby)
select 'PARTICIPANT', (select id from NetworkParticipant where name = 'Cormorant Inc.' limit 1), 'Humpback', 'PARTICIPANT', (select id from NetworkParticipant where name = 'Humpback Lines GmbH' limit 1), 1, 1, current_timestamp, 'Admin'
from ParticipantAlias
where not exists
(select * from ParticipantAlias where alias = 'Humpback' and ownerId = (select id from NetworkParticipant where name = 'Cormorant Inc.' limit 1))
limit 1;

insert into ParticipantAlias (ownertype, ownerid, alias, reftype, refid, prime, active, lastmodifieddate, lastmodifiedby)
select 'PARTICIPANT', (select id from NetworkParticipant where name = 'Cormorant Inc.' limit 1), 'Right', 'PARTICIPANT', (select id from NetworkParticipant where name = 'Right Group (Pty) Ltd' limit 1), 1, 1, current_timestamp, 'Admin'
from ParticipantAlias
where not exists
(select * from ParticipantAlias where alias = 'Right' and ownerId = (select id from NetworkParticipant where name = 'Cormorant Inc.' limit 1))
limit 1;

--

insert into NetworkParticipant (name, name1,  registered, headquarter, globalParentId, status, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
select 'Fulmar Handling LTD', 'Fulmar Handling LTD', 1, 0, null, 'Active', current_timestamp, 'Admin', current_timestamp, 'Admin'
from NetworkParticipant
where not exists
(select * from NetworkParticipant where name = 'Fulmar Handling LTD')
limit 1;

insert into Identifier (NetworkParticipantId, type, effectiveFrom, value, lastModifiedDate, lastModifiedBy)
select (select id from NetworkParticipant where name = 'Fulmar Handling LTD'), 'inttraCompanyId', current_timestamp, '999998', current_timestamp, 'Admin'
from Identifier
where not exists
(select * from Identifier where type = 'inttraCompanyId' and value = '999998')
limit 1;

insert into ParticipantAlias (ownertype, ownerid, alias, reftype, refid, prime, active, lastmodifieddate, lastmodifiedby)
select 'PARTICIPANT', (select id from NetworkParticipant where name = 'INTTRA' limit 1), 'Fulmar', 'PARTICIPANT', (select id from NetworkParticipant where name = 'Fulmar Handling LTD' limit 1), 1, 1, current_timestamp, 'Admin'
from ParticipantAlias
where not exists
(select * from ParticipantAlias where alias = 'Fulmar' and ownerid = (select id from NetworkParticipant where name = 'INTTRA' limit 1))
limit 1;

insert into ParticipantAlias (ownertype, ownerid, alias, reftype, refid, prime, active, lastmodifieddate, lastmodifiedby)
select 'PARTICIPANT', (select id from NetworkParticipant where name = 'Fulmar Handling LTD' limit 1), 'Cormorant', 'PARTICIPANT', (select id from NetworkParticipant where name = 'Fulmar Handling LTD' limit 1), 1, 1, current_timestamp, 'Admin'
from ParticipantAlias
where not exists
(select * from ParticipantAlias where alias = 'Fulmar' and ownerid = (select id from NetworkParticipant where name = 'Fulmar Handling LTD' limit 1))
limit 1;

insert into ParticipantAlias (ownertype, ownerid, alias, reftype, refid, prime, active, lastmodifieddate, lastmodifiedby)
select 'PARTICIPANT', (select id from NetworkParticipant where name = 'Fulmar Handling LTD' limit 1), 'Beluga', 'PARTICIPANT', (select id from NetworkParticipant where name = 'Beluga Ocean Logistics' limit 1), 1, 1, current_timestamp, 'Admin'
from ParticipantAlias
where not exists
(select * from ParticipantAlias where alias = 'Beluga' and ownerId = (select id from NetworkParticipant where name = 'Fulmar Handling LTD' limit 1))
limit 1;

insert into ParticipantAlias (ownertype, ownerid, alias, reftype, refid, prime, active, lastmodifieddate, lastmodifiedby)
select 'PARTICIPANT', (select id from NetworkParticipant where name = 'Fulmar Handling LTD' limit 1), 'Bowhead', 'PARTICIPANT', (select id from NetworkParticipant where name = 'Bowhead Global Shipping LTD' limit 1), 1, 1, current_timestamp, 'Admin'
from ParticipantAlias
where not exists
(select * from ParticipantAlias where alias = 'Bowhead' and ownerId = (select id from NetworkParticipant where name = 'Fulmar Handling LTD' limit 1))
limit 1;

insert into ParticipantAlias (ownertype, ownerid, alias, reftype, refid, prime, active, lastmodifieddate, lastmodifiedby)
select 'PARTICIPANT', (select id from NetworkParticipant where name = 'Fulmar Handling LTD' limit 1), 'Humpback', 'PARTICIPANT', (select id from NetworkParticipant where name = 'Humpback Lines GmbH' limit 1), 1, 1, current_timestamp, 'Admin'
from ParticipantAlias
where not exists
(select * from ParticipantAlias where alias = 'Humpback' and ownerId = (select id from NetworkParticipant where name = 'Fulmar Handling LTD' limit 1))
limit 1;

insert into ParticipantAlias (ownertype, ownerid, alias, reftype, refid, prime, active, lastmodifieddate, lastmodifiedby)
select 'PARTICIPANT', (select id from NetworkParticipant where name = 'Fulmar Handling LTD' limit 1), 'Right', 'PARTICIPANT', (select id from NetworkParticipant where name = 'Right Group (Pty) Ltd' limit 1), 1, 1, current_timestamp, 'Admin'
from ParticipantAlias
where not exists
(select * from ParticipantAlias where alias = 'Right' and ownerId = (select id from NetworkParticipant where name = 'Fulmar Handling LTD' limit 1))
limit 1;

--

insert into NetworkParticipant (globalId, name, name1,  registered, headquarter, globalParentId, status, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
select '50999', 'Gannet Services', 'Gannet Services', 1, 1, null, 'Active', current_timestamp, 'Admin', current_timestamp, 'Admin'
from NetworkParticipant
where not exists
(select * from NetworkParticipant where name = 'Gannet Services')
limit 1;

insert into Identifier (NetworkParticipantId, type, effectiveFrom, value, lastModifiedDate, lastModifiedBy)
select (select id from NetworkParticipant where name = 'Gannet Services'), 'inttraCompanyId', current_timestamp, '999997', current_timestamp, 'Admin'
from Identifier
where not exists
(select * from Identifier where type = 'inttraCompanyId' and value = '999997')
limit 1;

insert into ParticipantAlias (ownertype, ownerid, alias, reftype, refid, prime, active, lastmodifieddate, lastmodifiedby)
select 'PARTICIPANT', (select id from NetworkParticipant where name = 'INTTRA' limit 1), 'Gannet', 'PARTICIPANT', (select id from NetworkParticipant where name = 'Gannet Services' limit 1), 1, 1, current_timestamp, 'Admin'
from ParticipantAlias
where not exists
(select * from ParticipantAlias where alias = 'Gannet' and ownerid = (select id from NetworkParticipant where name = 'INTTRA' limit 1))
limit 1;

insert into ParticipantAlias (ownertype, ownerid, alias, reftype, refid, prime, active, lastmodifieddate, lastmodifiedby)
select 'PARTICIPANT', (select id from NetworkParticipant where name = 'INTTRA' limit 1), 'Gannet', 'PARTICIPANT', (select id from NetworkParticipant where name = 'Gannet Services' limit 1), 1, 1, current_timestamp, 'Admin'
from ParticipantAlias
where not exists
(select * from ParticipantAlias where alias = 'Gannet' and ownerid = (select id from NetworkParticipant where name = 'Gannet Services' limit 1))
limit 1;

--

insert into NetworkParticipant (globalId, name, name1, registered, headquarter, globalParentId, status, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
select '50999', 'Gannet Services (Miami)', 'Gannet Services (Miami)', 1, 0, (select id from NetworkParticipant where name = 'Gannet Services'), 'Active', current_timestamp, 'Admin', current_timestamp, 'Admin'
from NetworkParticipant
where not exists
(select * from NetworkParticipant where name = 'Gannet Services (Miami)')
limit 1;

insert into Identifier (NetworkParticipantId, type, effectiveFrom, value, lastModifiedDate, lastModifiedBy)
select (select id from NetworkParticipant where name = 'Gannet Services (Miami)'), 'inttraCompanyId', current_timestamp, '999996', current_timestamp, 'Admin'
from Identifier
where not exists
(select * from Identifier where type = 'inttraCompanyId' and value = '999996')
limit 1;

insert into ParticipantAlias (ownertype, ownerid, alias, reftype, refid, prime, active, lastmodifieddate, lastmodifiedby)
select 'PARTICIPANT', (select id from NetworkParticipant where name = 'INTTRA' limit 1), 'GannetMiami', 'PARTICIPANT', (select id from NetworkParticipant where name = 'Gannet Services (Miami)' limit 1), 1, 1, current_timestamp, 'Admin'
from ParticipantAlias
where not exists
(select * from ParticipantAlias where alias = 'GannetMiami' and ownerid = (select id from NetworkParticipant where name = 'INTTRA' limit 1))
limit 1;

insert into ParticipantAlias (ownertype, ownerid, alias, reftype, refid, prime, active, lastmodifieddate, lastmodifiedby)
select 'PARTICIPANT', (select id from NetworkParticipant where name = 'INTTRA' limit 1), 'GannetMiami', 'PARTICIPANT', (select id from NetworkParticipant where name = 'Gannet Services (Miami)' limit 1), 1, 1, current_timestamp, 'Admin'
from ParticipantAlias
where not exists
(select * from ParticipantAlias where alias = 'GannetMiami' and ownerid = (select id from NetworkParticipant where name = 'Gannet Services (Miami)' limit 1))
limit 1;

--

insert into NetworkParticipant (globalId, name, name1, registered, headquarter, globalParentId, status, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
select '50999', 'Gannet Services (Vancouver)', 'Gannet Services (Vancouver)', 1, 0, (select id from NetworkParticipant where name = 'Gannet Services'), 'Active', current_timestamp, 'Admin', current_timestamp, 'Admin'
from NetworkParticipant
where not exists
(select * from NetworkParticipant where name = 'Gannet Services (Vancouver)')
limit 1;

insert into Identifier (NetworkParticipantId, type, effectiveFrom, value, lastModifiedDate, lastModifiedBy)
select (select id from NetworkParticipant where name = 'Gannet Services (Vancouver)'), 'inttraCompanyId', current_timestamp, '999995', current_timestamp, 'Admin'
from Identifier
where not exists
(select * from Identifier where type = 'inttraCompanyId' and value = '999995')
limit 1;

insert into ParticipantAlias (ownertype, ownerid, alias, reftype, refid, prime, active, lastmodifieddate, lastmodifiedby)
select 'PARTICIPANT', (select id from NetworkParticipant where name = 'INTTRA' limit 1), 'GannetVancouver', 'PARTICIPANT', (select id from NetworkParticipant where name = 'Gannet Services (Vancouver)' limit 1), 1, 1, current_timestamp, 'Admin'
from ParticipantAlias
where not exists
(select * from ParticipantAlias where alias = 'GannetVancouver' and ownerid = (select id from NetworkParticipant where name = 'INTTRA' limit 1))
limit 1;

insert into ParticipantAlias (ownertype, ownerid, alias, reftype, refid, prime, active, lastmodifieddate, lastmodifiedby)
select 'PARTICIPANT', (select id from NetworkParticipant where name = 'INTTRA' limit 1), 'GannetVancouver', 'PARTICIPANT', (select id from NetworkParticipant where name = 'Gannet Services (Vancouver)' limit 1), 1, 1, current_timestamp, 'Admin'
from ParticipantAlias
where not exists
(select * from ParticipantAlias where alias = 'GannetVancouver' and ownerid = (select id from NetworkParticipant where name = 'Gannet Services (Vancouver)' limit 1))
limit 1;

--

insert into NetworkParticipant (globalId, name, name1, registered, headquarter, globalParentId, status, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
select '50999', 'Gannet Services (Panama City)', 'Gannet Services (Panama City)', 1, 0, (select id from NetworkParticipant where name = 'Gannet Services'), 'Active', current_timestamp, 'Admin', current_timestamp, 'Admin'
from NetworkParticipant
where not exists
(select * from NetworkParticipant where name = 'Gannet Services (Panama City)')
limit 1;

insert into Identifier (NetworkParticipantId, type, effectiveFrom, value, lastModifiedDate, lastModifiedBy)
select (select id from NetworkParticipant where name = 'Gannet Services (Panama City)'), 'inttraCompanyId', current_timestamp, '999994', current_timestamp, 'Admin'
from Identifier
where not exists
(select * from Identifier where type = 'inttraCompanyId' and value = '999994')
limit 1;

insert into ParticipantAlias (ownertype, ownerid, alias, reftype, refid, prime, active, lastmodifieddate, lastmodifiedby)
select 'PARTICIPANT', (select id from NetworkParticipant where name = 'INTTRA' limit 1), 'GannetPanamaCity', 'PARTICIPANT', (select id from NetworkParticipant where name = 'Gannet Services (Panama City)' limit 1), 1, 1, current_timestamp, 'Admin'
from ParticipantAlias
where not exists
(select * from ParticipantAlias where alias = 'GannetPanamaCity' and ownerid = (select id from NetworkParticipant where name = 'INTTRA' limit 1))
limit 1;

insert into ParticipantAlias (ownertype, ownerid, alias, reftype, refid, prime, active, lastmodifieddate, lastmodifiedby)
select 'PARTICIPANT', (select id from NetworkParticipant where name = 'INTTRA' limit 1), 'GannetPanamaCity', 'PARTICIPANT', (select id from NetworkParticipant where name = 'Gannet Services (Panama City)' limit 1), 1, 1, current_timestamp, 'Admin'
from ParticipantAlias
where not exists
(select * from ParticipantAlias where alias = 'GannetPanamaCity' and ownerid = (select id from NetworkParticipant where name = 'Gannet Services (Panama City)' limit 1))
limit 1;

--

insert into NetworkParticipant (name, name1,  registered, headquarter, globalParentId, status, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
select 'Jaeger Freight Services', 'Jaeger Freight Services', 1, 0, null, 'Active', current_timestamp, 'Admin', current_timestamp, 'Admin'
from NetworkParticipant
where not exists
(select * from NetworkParticipant where name = 'Jaeger Freight Services')
limit 1;

insert into Identifier (NetworkParticipantId, type, effectiveFrom, value, lastModifiedDate, lastModifiedBy)
select (select id from NetworkParticipant where name = 'Jaeger Freight Services'), 'inttraCompanyId', current_timestamp, '999993', current_timestamp, 'Admin'
from Identifier
where not exists
(select * from Identifier where type = 'inttraCompanyId' and value = '999993')
limit 1;

insert into ParticipantAlias (ownertype, ownerid, alias, reftype, refid, prime, active, lastmodifieddate, lastmodifiedby)
select 'PARTICIPANT', (select id from NetworkParticipant where name = 'INTTRA' limit 1), 'Jaeger', 'PARTICIPANT', (select id from NetworkParticipant where name = 'Jaeger Freight Services' limit 1), 1, 1, current_timestamp, 'Admin'
from ParticipantAlias
where not exists
(select * from ParticipantAlias where alias = 'Jaeger' and ownerid = (select id from NetworkParticipant where name = 'INTTRA' limit 1))
limit 1;

insert into ParticipantAlias (ownertype, ownerid, alias, reftype, refid, prime, active, lastmodifieddate, lastmodifiedby)
select 'PARTICIPANT', (select id from NetworkParticipant where name = 'INTTRA' limit 1), 'Jaeger', 'PARTICIPANT', (select id from NetworkParticipant where name = 'Jaeger Freight Services' limit 1), 1, 1, current_timestamp, 'Admin'
from ParticipantAlias
where not exists
(select * from ParticipantAlias where alias = 'Jaeger' and ownerid = (select id from NetworkParticipant where name = 'Jaeger Freight Services' limit 1))
limit 1;

insert into ParticipantAlias (ownertype, ownerid, alias, reftype, refid, prime, active, lastmodifieddate, lastmodifiedby)
select 'PARTICIPANT', (select id from NetworkParticipant where name = 'Jaeger Freight Services' limit 1), 'Beluga', 'PARTICIPANT', (select id from NetworkParticipant where name = 'Beluga Ocean Logistics' limit 1), 1, 1, current_timestamp, 'Admin'
from ParticipantAlias
where not exists
(select * from ParticipantAlias where alias = 'Beluga' and ownerId = (select id from NetworkParticipant where name = 'Jaeger Freight Services' limit 1))
limit 1;

insert into ParticipantAlias (ownertype, ownerid, alias, reftype, refid, prime, active, lastmodifieddate, lastmodifiedby)
select 'PARTICIPANT', (select id from NetworkParticipant where name = 'Jaeger Freight Services' limit 1), 'Bowhead', 'PARTICIPANT', (select id from NetworkParticipant where name = 'Bowhead Global Shipping LTD' limit 1), 1, 1, current_timestamp, 'Admin'
from ParticipantAlias
where not exists
(select * from ParticipantAlias where alias = 'Bowhead' and ownerId = (select id from NetworkParticipant where name = 'Jaeger Freight Services' limit 1))
limit 1;

insert into ParticipantAlias (ownertype, ownerid, alias, reftype, refid, prime, active, lastmodifieddate, lastmodifiedby)
select 'PARTICIPANT', (select id from NetworkParticipant where name = 'Jaeger Freight Services' limit 1), 'Humpback', 'PARTICIPANT', (select id from NetworkParticipant where name = 'Humpback Lines GmbH' limit 1), 1, 1, current_timestamp, 'Admin'
from ParticipantAlias
where not exists
(select * from ParticipantAlias where alias = 'Humpback' and ownerId = (select id from NetworkParticipant where name = 'Jaeger Freight Services' limit 1))
limit 1;

insert into ParticipantAlias (ownertype, ownerid, alias, reftype, refid, prime, active, lastmodifieddate, lastmodifiedby)
select 'PARTICIPANT', (select id from NetworkParticipant where name = 'Jaeger Freight Services' limit 1), 'Right', 'PARTICIPANT', (select id from NetworkParticipant where name = 'Right Group (Pty) Ltd' limit 1), 1, 1, current_timestamp, 'Admin'
from ParticipantAlias
where not exists
(select * from ParticipantAlias where alias = 'Right' and ownerId = (select id from NetworkParticipant where name = 'Jaeger Freight Services' limit 1))
limit 1;

--

insert into NetworkParticipant (name, name1,  registered, headquarter, globalParentId, status, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
select 'Petrel Ocean Dynamics', 'Petrel Ocean Dynamics', 1, 0, null, 'Active', current_timestamp, 'Admin', current_timestamp, 'Admin'
from NetworkParticipant
where not exists
(select * from NetworkParticipant where name = 'Petrel Ocean Dynamics')
limit 1;

insert into Identifier (NetworkParticipantId, type, effectiveFrom, value, lastModifiedDate, lastModifiedBy)
select (select id from NetworkParticipant where name = 'Petrel Ocean Dynamics'), 'inttraCompanyId', current_timestamp, '999992', current_timestamp, 'Admin'
from Identifier
where not exists
(select * from Identifier where type = 'inttraCompanyId' and value = '999992')
limit 1;

insert into ParticipantAlias (ownertype, ownerid, alias, reftype, refid, prime, active, lastmodifieddate, lastmodifiedby)
select 'PARTICIPANT', (select id from NetworkParticipant where name = 'INTTRA' limit 1), 'Petrel', 'PARTICIPANT', (select id from NetworkParticipant where name = 'Petrel Ocean Dynamics' limit 1), 1, 1, current_timestamp, 'Admin'
from ParticipantAlias
where not exists
(select * from ParticipantAlias where alias = 'Petrel' and ownerid = (select id from NetworkParticipant where name = 'INTTRA' limit 1))
limit 1;

insert into ParticipantAlias (ownertype, ownerid, alias, reftype, refid, prime, active, lastmodifieddate, lastmodifiedby)
select 'PARTICIPANT', (select id from NetworkParticipant where name = 'INTTRA' limit 1), 'Petrel', 'PARTICIPANT', (select id from NetworkParticipant where name = 'Petrel Ocean Dynamics' limit 1), 1, 1, current_timestamp, 'Admin'
from ParticipantAlias
where not exists
(select * from ParticipantAlias where alias = 'Petrel' and ownerid = (select id from NetworkParticipant where name = 'Petrel Ocean Dynamics' limit 1))
limit 1;

insert into ParticipantAlias (ownertype, ownerid, alias, reftype, refid, prime, active, lastmodifieddate, lastmodifiedby)
select 'PARTICIPANT', (select id from NetworkParticipant where name = 'Petrel Ocean Dynamics' limit 1), 'Beluga', 'PARTICIPANT', (select id from NetworkParticipant where name = 'Beluga Ocean Logistics' limit 1), 1, 1, current_timestamp, 'Admin'
from ParticipantAlias
where not exists
(select * from ParticipantAlias where alias = 'Beluga' and ownerId = (select id from NetworkParticipant where name = 'Petrel Ocean Dynamics' limit 1))
limit 1;

insert into ParticipantAlias (ownertype, ownerid, alias, reftype, refid, prime, active, lastmodifieddate, lastmodifiedby)
select 'PARTICIPANT', (select id from NetworkParticipant where name = 'Petrel Ocean Dynamics' limit 1), 'Bowhead', 'PARTICIPANT', (select id from NetworkParticipant where name = 'Bowhead Global Shipping LTD' limit 1), 1, 1, current_timestamp, 'Admin'
from ParticipantAlias
where not exists
(select * from ParticipantAlias where alias = 'Bowhead' and ownerId = (select id from NetworkParticipant where name = 'Petrel Ocean Dynamics' limit 1))
limit 1;

insert into ParticipantAlias (ownertype, ownerid, alias, reftype, refid, prime, active, lastmodifieddate, lastmodifiedby)
select 'PARTICIPANT', (select id from NetworkParticipant where name = 'Petrel Ocean Dynamics' limit 1), 'Humpback', 'PARTICIPANT', (select id from NetworkParticipant where name = 'Humpback Lines GmbH' limit 1), 1, 1, current_timestamp, 'Admin'
from ParticipantAlias
where not exists
(select * from ParticipantAlias where alias = 'Humpback' and ownerId = (select id from NetworkParticipant where name = 'Petrel Ocean Dynamics' limit 1))
limit 1;

insert into ParticipantAlias (ownertype, ownerid, alias, reftype, refid, prime, active, lastmodifieddate, lastmodifiedby)
select 'PARTICIPANT', (select id from NetworkParticipant where name = 'Petrel Ocean Dynamics' limit 1), 'Right', 'PARTICIPANT', (select id from NetworkParticipant where name = 'Right Group (Pty) Ltd' limit 1), 1, 1, current_timestamp, 'Admin'
from ParticipantAlias
where not exists
(select * from ParticipantAlias where alias = 'Right' and ownerId = (select id from NetworkParticipant where name = 'Petrel Ocean Dynamics' limit 1))
limit 1;

--

insert into NetworkParticipant (name, name1,  registered, headquarter, globalParentId, status, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
select 'Shearwater Specialty Forwarding', 'Shearwater Specialty Forwarding', 1, 0, null, 'Active', current_timestamp, 'Admin', current_timestamp, 'Admin'
from NetworkParticipant
where not exists
(select * from NetworkParticipant where name = 'Shearwater Specialty Forwarding')
limit 1;

insert into Identifier (NetworkParticipantId, type, effectiveFrom, value, lastModifiedDate, lastModifiedBy)
select (select id from NetworkParticipant where name = 'Shearwater Specialty Forwarding'), 'inttraCompanyId', current_timestamp, '999991', current_timestamp, 'Admin'
from Identifier
where not exists
(select * from Identifier where type = 'inttraCompanyId' and value = '999991')
limit 1;

insert into ParticipantAlias (ownertype, ownerid, alias, reftype, refid, prime, active, lastmodifieddate, lastmodifiedby)
select 'PARTICIPANT', (select id from NetworkParticipant where name = 'INTTRA' limit 1), 'Shearwater', 'PARTICIPANT', (select id from NetworkParticipant where name = 'Shearwater Specialty Forwarding' limit 1), 1, 1, current_timestamp, 'Admin'
from ParticipantAlias
where not exists
(select * from ParticipantAlias where alias = 'Shearwater' and ownerid = (select id from NetworkParticipant where name = 'INTTRA' limit 1))
limit 1;

insert into ParticipantAlias (ownertype, ownerid, alias, reftype, refid, prime, active, lastmodifieddate, lastmodifiedby)
select 'PARTICIPANT', (select id from NetworkParticipant where name = 'INTTRA' limit 1), 'Shearwater', 'PARTICIPANT', (select id from NetworkParticipant where name = 'Shearwater Specialty Forwarding' limit 1), 1, 1, current_timestamp, 'Admin'
from ParticipantAlias
where not exists
(select * from ParticipantAlias where alias = 'Shearwater' and ownerid = (select id from NetworkParticipant where name = 'Shearwater Speciality Forwarding' limit 1))
limit 1;

insert into ParticipantAlias (ownertype, ownerid, alias, reftype, refid, prime, active, lastmodifieddate, lastmodifiedby)
select 'PARTICIPANT', (select id from NetworkParticipant where name = 'Shearwater Specialty Forwarding' limit 1), 'Beluga', 'PARTICIPANT', (select id from NetworkParticipant where name = 'Beluga Ocean Logistics' limit 1), 1, 1, current_timestamp, 'Admin'
from ParticipantAlias
where not exists
(select * from ParticipantAlias where alias = 'Beluga' and ownerId = (select id from NetworkParticipant where name = 'Shearwater Specialty Forwarding' limit 1))
limit 1;

insert into ParticipantAlias (ownertype, ownerid, alias, reftype, refid, prime, active, lastmodifieddate, lastmodifiedby)
select 'PARTICIPANT', (select id from NetworkParticipant where name = 'Shearwater Specialty Forwarding' limit 1), 'Bowhead', 'PARTICIPANT', (select id from NetworkParticipant where name = 'Bowhead Global Shipping LTD' limit 1), 1, 1, current_timestamp, 'Admin'
from ParticipantAlias
where not exists
(select * from ParticipantAlias where alias = 'Bowhead' and ownerId = (select id from NetworkParticipant where name = 'Shearwater Specialty Forwarding' limit 1))
limit 1;

insert into ParticipantAlias (ownertype, ownerid, alias, reftype, refid, prime, active, lastmodifieddate, lastmodifiedby)
select 'PARTICIPANT', (select id from NetworkParticipant where name = 'Shearwater Specialty Forwarding' limit 1), 'Humpback', 'PARTICIPANT', (select id from NetworkParticipant where name = 'Humpback Lines GmbH' limit 1), 1, 1, current_timestamp, 'Admin'
from ParticipantAlias
where not exists
(select * from ParticipantAlias where alias = 'Humpback' and ownerId = (select id from NetworkParticipant where name = 'Shearwater Specialty Forwarding' limit 1))
limit 1;

insert into ParticipantAlias (ownertype, ownerid, alias, reftype, refid, prime, active, lastmodifieddate, lastmodifiedby)
select 'PARTICIPANT', (select id from NetworkParticipant where name = 'Shearwater Specialty Forwarding' limit 1), 'Right', 'PARTICIPANT', (select id from NetworkParticipant where name = 'Right Group (Pty) Ltd' limit 1), 1, 1, current_timestamp, 'Admin'
from ParticipantAlias
where not exists
(select * from ParticipantAlias where alias = 'Right' and ownerId = (select id from NetworkParticipant where name = 'Shearwater Specialty Forwarding' limit 1))
limit 1;

