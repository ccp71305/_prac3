/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
/*Table structure for table `Client` */

DROP TABLE IF EXISTS `LegalAgreement`;

CREATE TABLE `LegalAgreement` (
  `legalAgreementId` int(40) NOT NULL,
  `version` varchar(10) NULL DEFAULT NULL,
  `creationDate` datetime NOT NULL ,
  PRIMARY KEY (`legalAgreementId`)
) ENGINE=InnoDB;

INSERT INTO Network.LegalAgreement (legalAgreementId, version, creationDate) VALUES(1, 'dummy', STR_TO_DATE('05-MAR-06', '%d-%M-%Y'));
INSERT INTO Network.LegalAgreement (legalAgreementId, version, creationDate) VALUES(2, '1.0', STR_TO_DATE('05-MAR-06', '%d-%M-%Y'));
INSERT INTO Network.LegalAgreement (legalAgreementId, version, creationDate) VALUES(3, '2.0', STR_TO_DATE('18-FEB-12', '%d-%M-%Y'));
INSERT INTO Network.LegalAgreement (legalAgreementId, version, creationDate) VALUES(5, '4.0', STR_TO_DATE('24-JUN-17', '%d-%M-%Y'));
INSERT INTO Network.LegalAgreement (legalAgreementId, version, creationDate) VALUES(6, '5.0', STR_TO_DATE('24-JUL-17', '%d-%M-%Y'));
INSERT INTO Network.LegalAgreement (legalAgreementId, version, creationDate) VALUES(7, '6.0', STR_TO_DATE('07-OCT-17', '%d-%M-%Y'));

DROP TABLE IF EXISTS `UserLegalAgreement`;

CREATE TABLE `UserLegalAgreement` (
  `userId` int(40) NOT NULL,
  `legalAgreementId` int(40) NOT NULL,
  `signedDate` datetime NOT NULL ,
  PRIMARY KEY (`userid`, `legalAgreementId`),
  CONSTRAINT `UserLegalAgreement_ibfk_1` FOREIGN KEY (`userId`) REFERENCES `User` (`userId`),
  CONSTRAINT `UserLegalAgreement_ibfk_2` FOREIGN KEY (`legalAgreementId`) REFERENCES `LegalAgreement` (`legalAgreementId`)
) ENGINE=InnoDB;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
