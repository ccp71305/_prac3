ALTER TABLE `Address`
    CHANGE COLUMN `country` `country` VARCHAR(70) NULL DEFAULT NULL AFTER `subdivision`,
   	CHANGE COLUMN `subdivision` `subdivision` VARCHAR(70) NULL DEFAULT NULL AFTER `city`,
   	CHANGE COLUMN `city` `city` VARCHAR(256) NULL DEFAULT NULL AFTER `postalCode`;
