DROP TABLE IF EXISTS `DummyTestingDbMigrationJDKUpgrade`;

CREATE TABLE `DummyTestingDbMigrationJDKUpgrade`
(
    `id`               int(40)      NOT NULL ,
    `ICId`             int(11)      NOT NULL,
    `name`           VARCHAR(256) NOT NULL,
    `lastModifiedDate` datetime    DEFAULT CURRENT_TIMESTAMP,
    `lastModifiedBy`   varchar(35) DEFAULT NULL
);

