ALTER TABLE `RewardTierRanges` ADD `maxGTARegistrationCount` int(100);

UPDATE `RewardTierRanges` SET `maxGTARegistrationCount` = 1 WHERE level='Level 1' and tier='Silver';
UPDATE `RewardTierRanges` SET `maxGTARegistrationCount` = 2 WHERE level='Level 2' and tier='Silver';
UPDATE `RewardTierRanges` SET `maxGTARegistrationCount` = 4 WHERE level='Level 3' and tier='Silver';
UPDATE `RewardTierRanges` SET `maxGTARegistrationCount` = 1 WHERE level='Level 1' and tier='Gold';
UPDATE `RewardTierRanges` SET `maxGTARegistrationCount` = 2 WHERE level='Level 2' and tier='Gold';
UPDATE `RewardTierRanges` SET `maxGTARegistrationCount` = 4 WHERE level='Level 3' and tier='Gold';
UPDATE `RewardTierRanges` SET `maxGTARegistrationCount` = 1 WHERE level='Level 1' and tier='Platinum';
UPDATE `RewardTierRanges` SET `maxGTARegistrationCount` = 2 WHERE level='Level 2' and tier='Platinum';
UPDATE `RewardTierRanges` SET `maxGTARegistrationCount` = 4 WHERE level='Level 3' and tier='Platinum';
