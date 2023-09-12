-- creating Hs_chapter_bkp
CREATE TABLE `HSChapter_BKP` (
                                 `code` varchar(4) NOT NULL DEFAULT '',
                                 `description` varchar(512) NOT NULL,
                                 `active` tinyint(1) NOT NULL DEFAULT '1',
                                 `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
                                 `lastModifiedBy` varchar(35) DEFAULT NULL,
                                 PRIMARY KEY (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
-- creating Hs_Sub_chapter_bkp
CREATE TABLE `HSSubChapter_BKP` (
                                    `code` varchar(8) NOT NULL DEFAULT '',
                                    `chapter` varchar(4) NOT NULL,
                                    `description` varchar(512) NOT NULL,
                                    `active` tinyint(1) NOT NULL DEFAULT '1',
                                    `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
                                    `lastModifiedBy` varchar(35) DEFAULT NULL,
                                    PRIMARY KEY (`code`),
                                    KEY `chapter` (`chapter`),
                                    CONSTRAINT `HSSubChapter_ibfk_1_BKP` FOREIGN KEY (`chapter`) REFERENCES `HSChapter_BKP` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
-- creating Hs_code_bkp
CREATE TABLE `HSCode_BKP` (
                              `code` varchar(12) NOT NULL DEFAULT '',
                              `subChapter` varchar(8) NOT NULL,
                              `chapter` varchar(4) NOT NULL,
                              `description` varchar(512) NOT NULL,
                              `active` tinyint(1) NOT NULL DEFAULT '1',
                              `lastModifiedDate` datetime DEFAULT CURRENT_TIMESTAMP,
                              `lastModifiedBy` varchar(35) DEFAULT NULL,
                              PRIMARY KEY (`code`),
                              KEY `chapter` (`chapter`),
                              KEY `subChapter` (`subChapter`),
                              CONSTRAINT `HSCode_ibfk_1_BKP` FOREIGN KEY (`chapter`) REFERENCES `HSChapter_BKP` (`code`),
                              CONSTRAINT `HSCode_ibfk_2_BKP` FOREIGN KEY (`subChapter`) REFERENCES `HSSubChapter_BKP` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
-- Getting the data backup from the existing  tables
-- inserting data to the BKP table from HSChapter
INSERT into HSChapter_BKP(select * from HSChapter);
-- inserting data to the BKP table from HSSubChapter
INSERT into HSSubChapter_BKP(select * from HSSubChapter);
-- inserting data to the BKP table from HSCode
INSERT into HSCode_BKP(select * from HSCode);
-- Truncating the Existing tables that is
SET FOREIGN_KEY_CHECKS = 0;
    -- Truncating the HSChapter
TRUNCATE HSChapter;
-- Truncating the HSSubChapter
TRUNCATE HSSubChapter;
-- Truncating the HSCode
TRUNCATE HSCode;
SET FOREIGN_KEY_CHECKS = 1;