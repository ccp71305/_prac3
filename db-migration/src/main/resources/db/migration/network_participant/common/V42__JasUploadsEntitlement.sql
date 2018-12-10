-- Set up Jas to have entitlement for uploads, all envs have 190 as npId for hq. Ignore if tests do not have np id or module set up

INSERT IGNORE INTO `Entitlement` (`networkParticipantId`, `module`, `effectiveStartDt`, `lastModifiedBy`, `lastModifiedDt`)
  VALUES ('190', 'Uploads', '2018-12-10 00:00:00', 'Admin', '2018-12-10 00:00:00');