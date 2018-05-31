ALTER TABLE `Token` ADD COLUMN switchCompanyId int(40) NULL;
ALTER TABLE `Token` ADD COLUMN switchLoginName varchar(256) NULL;
ALTER TABLE `Token` ADD COLUMN contextSwitchType varchar(25) NULL;

ALTER TABLE `Role` ADD COLUMN readOnly boolean NULL default false;

Update `Role` set readOnly = true where role in ('NETWORK_USER', 'CAM_USER', 'SUPPLY_VIEW', 'ALLOCATION_VIEW', 'FORECAST_VIEW', 'BOOKING_USER', 'OCEANSCHEDULE_USER');
