insert into Connections (globalNetworkParticipantId, sourceNetworkParticipantId, targetNetworkParticipantId, module, type, active, lastModifiedDate, lastModifiedBy)
select (select id from NetworkParticipant where name = 'Cormorant Inc.' limit 1),
(select id from NetworkParticipant where name = 'Cormorant Inc.' limit 1),
(select id from NetworkParticipant where name = 'Beluga Ocean Logistics' limit 1), 'booking', 'carrier', 1, current_timestamp, 'Admin' from Connections
where not exists
(select * from Connections where
globalNetworkParticipantId = (select id from NetworkParticipant where name = 'Cormorant Inc.' limit 1) and
sourceNetworkParticipantId = (select id from NetworkParticipant where name = 'Cormorant Inc.' limit 1) and
targetNetworkParticipantId = (select id from NetworkParticipant where name = 'Beluga Ocean Logistics' limit 1) and
module = 'booking')
limit 1;

insert into Connections (globalNetworkParticipantId, sourceNetworkParticipantId, targetNetworkParticipantId, module, type, active, lastModifiedDate, lastModifiedBy)
select (select id from NetworkParticipant where name = 'Gannet Services' limit 1),
(select id from NetworkParticipant where name = 'Gannet Services' limit 1),
(select id from NetworkParticipant where name = 'Beluga Ocean Logistics' limit 1), 'booking', 'carrier', 1, current_timestamp, 'Admin' from Connections
where not exists
(select * from Connections where
globalNetworkParticipantId = (select id from NetworkParticipant where name = 'Gannet Services' limit 1) and
sourceNetworkParticipantId = (select id from NetworkParticipant where name = 'Gannet Services' limit 1) and
targetNetworkParticipantId = (select id from NetworkParticipant where name = 'Beluga Ocean Logistics' limit 1) and
module = 'booking')
limit 1;

insert into Connections (globalNetworkParticipantId, sourceNetworkParticipantId, targetNetworkParticipantId, module, type, active, lastModifiedDate, lastModifiedBy)
select (select id from NetworkParticipant where name = 'Gannet Services (Miami)' limit 1),
(select id from NetworkParticipant where name = 'Gannet Services (Miami)' limit 1),
(select id from NetworkParticipant where name = 'Right Group (Pty) Ltd' limit 1), 'booking', 'carrier', 1, current_timestamp, 'Admin' from Connections
where not exists
(select * from Connections where
globalNetworkParticipantId = (select id from NetworkParticipant where name = 'Gannet Services (Miami)' limit 1) and
sourceNetworkParticipantId = (select id from NetworkParticipant where name = 'Gannet Services (Miami)' limit 1) and
targetNetworkParticipantId = (select id from NetworkParticipant where name = 'Right Group (Pty) Ltd' limit 1) and
module = 'booking')
limit 1;
