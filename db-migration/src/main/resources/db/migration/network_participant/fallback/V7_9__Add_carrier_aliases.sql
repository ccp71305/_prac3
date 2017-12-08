CREATE TABLE IF NOT EXISTS `ParticipantAlias` (
  `id` int(11) unsigned NOT NULL AUTO_INCREMENT,
  `ownerType` varchar(35) NOT NULL,
  `ownerId` int(11) unsigned NOT NULL,
  `alias` varchar(35) NOT NULL,
  `refType` varchar(35) NOT NULL,
  `refId` int(11) unsigned NOT NULL,
  `prime` tinyint(1) unsigned NOT NULL DEFAULT '0',
  `active` tinyint(1) unsigned NOT NULL DEFAULT '1',
  `lastModifiedDate` datetime DEFAULT NULL,
  `lastModifiedBy` varchar(35) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `ownerId` (`ownerId`)
) ENGINE=InnoDB;

INSERT INTO ParticipantAlias (ownerType, ownerId, alias, refType, refId, prime, active, lastModifiedDate, lastModifiedBy) VALUES ('PARTICIPANT', 119, 'random carrier''s alias', 'PARTICIPANT', 120, 1, 1, '2017-09-04 08:33:28', null);
INSERT INTO ParticipantAlias (ownerType, ownerId, alias, refType, refId, prime, active, lastModifiedDate, lastModifiedBy) VALUES ('PARTICIPANT', 119, 'another random carrier''s alias', 'PARTICIPANT', 124, 1, 1, '2017-09-04 08:33:28', null);