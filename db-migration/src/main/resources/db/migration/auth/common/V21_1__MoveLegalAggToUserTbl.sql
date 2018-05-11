DROP TABLE IF EXISTS `UserLegalAgreement`;

ALTER TABLE Network.User ADD COLUMN lastLegalAgreementId int(40) NULL ;
