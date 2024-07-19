USE BillOfLading;

DROP TABLE IF EXISTS `BillOfLading`.`RetryRequest`;

CREATE TABLE `BillOfLading`.`RetryRequest`
(
    `id`                int(11) unsigned NOT NULL AUTO_INCREMENT,
    `workspaceFilePath` varchar(2056) NOT NULL,
    `retryCount`        int(11) unsigned NOT NULL,
    `nextRetryDate`     datetime DEFAULT NULL,
    `workflowId`        varchar(64)   NOT NULL,
    `status`            varchar(35)   NOT NULL,
    PRIMARY KEY (`id`),
    INDEX               `retryDate_idx` (`nextRetryDate`)
) ENGINE=InnoDB;
