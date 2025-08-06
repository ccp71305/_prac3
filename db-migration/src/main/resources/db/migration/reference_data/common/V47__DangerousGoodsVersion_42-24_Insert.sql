INSERT INTO Network.DangerousGoodsVersion (imdgVersion,effectiveFrom,effectiveUntil,createdDate,createdBy,lastModifiedDate,lastModifiedBy)
VALUES ('42-24',CURRENT_TIMESTAMP, DATE_ADD(CURRENT_TIMESTAMP,INTERVAL 3 YEAR),CURRENT_TIMESTAMP,'admin',CURRENT_TIMESTAMP,'admin');

UPDATE Network.DangerousGoodsVersion set effectiveUntil = DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 1 DAY), lastModifiedDate = CURRENT_TIMESTAMP WHERE imdgVersion = '41-22';