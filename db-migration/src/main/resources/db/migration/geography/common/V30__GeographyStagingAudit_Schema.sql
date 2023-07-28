ALTER TABLE Network.GeographyStagingAudit MODIFY COLUMN importStatusReason varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL;
ALTER TABLE Network.GeographyStagingAudit MODIFY COLUMN importFileLocation varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL;
