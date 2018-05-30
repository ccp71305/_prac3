ALTER TABLE `Token` ADD COLUMN sessionCompanyId int(40) NULL;
ALTER TABLE `Token` ADD COLUMN sessionLoginName varchar(256) NULL;
ALTER TABLE `Token` ADD COLUMN sessionSwitchType varchar(25) NULL;

ALTER TABLE `Role` ADD COLUMN readOnly boolean NULL default false;