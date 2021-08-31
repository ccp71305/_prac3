ALTER TABLE `Rewards` DROP PRIMARY KEY, ADD PRIMARY KEY(`companyId`, `recordType`, `lastCalculatedDate`);
