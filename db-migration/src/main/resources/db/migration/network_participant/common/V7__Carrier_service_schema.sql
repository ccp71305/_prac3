
CREATE TABLE IF NOT EXISTS `CarrierService` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(255) NOT NULL,
  `inttraCompanyId` INT(11) NOT NULL,
  PRIMARY KEY (`id`));

CREATE TABLE IF NOT EXISTS `CarrierServicePort` (
  `serviceId` INT NOT NULL,
  `locationId` INT NOT NULL,
  `direction` VARCHAR(1) NOT NULL,
  `portOrder` INT NOT NULL,
  `transitTime` INT NULL);

ALTER TABLE `CarrierServicePort`
	ADD CONSTRAINT `FK_CarrierServicePort_CarrierService` FOREIGN KEY (`serviceId`) REFERENCES `CarrierService` (`id`);