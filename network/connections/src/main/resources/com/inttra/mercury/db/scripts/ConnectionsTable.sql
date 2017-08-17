CREATE DATABASE IF NOT EXISTS Network;
USE Network;

DROP TABLE IF EXISTS connections;

CREATE TABLE `connections` (
  `sourceNetworkParticipantId` int(11) NOT NULL,
  `targetNetworkParticipantId` int(11) NOT NULL,
  `globalNetworkParticipantId` int(11) NOT NULL,
  `module` varchar(70) COLLATE utf8mb4_unicode_ci NOT NULL,
  `type` enum('customer') COLLATE utf8mb4_unicode_ci NOT NULL,
  `active` tinyint(1) NOT NULL DEFAULT '1',
  `lastModifiedDate` datetime DEFAULT NULL,
  `lastModifiedBy` varchar(35) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`sourceNetworkParticipantId`,`targetNetworkParticipantId`)
);
