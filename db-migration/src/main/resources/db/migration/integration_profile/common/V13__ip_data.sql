/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

-- Add Format for IB XML Booking Request, OB XML Control.  Update Context code for FA formats. Remove inactive formats.

INSERT INTO `Format` (`Id`, `code`,`format`,`directionCode`,`envelopeCode`, `contextCode`,`description`, `inttraVersion`,`envelopeVersion`,`grouped`, `active`, `createdDate`,  `createdBy`,`lastModifiedDate`,`lastModifiedBy`)  
VALUES (null,'I_BK_XML_V_2_0','RequestBooking', 'inbound', 'XML', 'requestBooking', 'BR2_XML_IN', '2', null, 0, 1, '2018-04-15 12:00:00', 'admin', '2018-04-15 12:00:00', 'admin');

INSERT INTO `Format` (`Id`, `code`,`format`,`directionCode`,`envelopeCode`, `contextCode`,`description`, `inttraVersion`,`envelopeVersion`,`grouped`, `active`, `createdDate`,  `createdBy`,`lastModifiedDate`,`lastModifiedBy`)  
VALUES (null,'CONTRLX_XML_O','CONTRL', 'outbound', 'XML', 'messageFA', 'CONTRLX_XML_O', '1', null, 0, 1, '2018-04-15 12:00:00', 'admin', '2018-04-15 12:00:00', 'admin');

UPDATE `Format` set `contextCode` = 'messageFA', `lastModifiedDate` = '2018-04-15 12:00:00' where `code` = 'O_UN_997_4010_V_1_0';
UPDATE `Format` set `contextCode` = 'messageFA', `lastModifiedDate` = '2018-04-15 12:00:00' where `code` = 'O_UN_997_5030_V_1_0';
UPDATE `Format` set `envelopeVersion` = 'D99B', `lastModifiedDate` = '2018-04-15 12:00:00' where `code` = 'O_BK_IFTMBC_D99B_V_2_0';

DELETE FROM `Format` where `code` = '3012_4010_OUT_LOWES';
DELETE FROM `Format` where `code` = '3012_5040_OUT_LOWES';
DELETE FROM `Format` where `code` = '304_4010_IN_SI3_BDP';
DELETE FROM `Format` where `code` = '304_4010_IN_SI3_COLLAPSE';
DELETE FROM `Format` where `code` = '304_4010_IN_SI3_OCS';
DELETE FROM `Format` where `code` = '304_4010_IN_SI3_SHIPCO';
DELETE FROM `Format` where `code` = '310_4010_XML_OUT';
DELETE FROM `Format` where `code` = '310_4010_XML_OUT_GP';
DELETE FROM `Format` where `code` = '310_4010_XML_OUT_GTN';
DELETE FROM `Format` where `code` = '310_4010_XML_OUT_HONEY';
DELETE FROM `Format` where `code` = '315_4010_OUT_PIER1';
DELETE FROM `Format` where `code` = 'ACK_XML_IN_DB';
DELETE FROM `Format` where `code` = 'APERAKD_XML_IN_DB';
DELETE FROM `Format` where `code` = 'APERAKP_XML_OUT_SAMSUNG';
DELETE FROM `Format` where `code` = 'APERAKR_XML_IN_DB';
DELETE FROM `Format` where `code` = 'BL_XML_OUT';
DELETE FROM `Format` where `code` = 'BL_XML_OUT_DESC';
DELETE FROM `Format` where `code` = 'I_BK_300_4010_DUPONT';
DELETE FROM `Format` where `code` = 'I_BK_300_4010_V_1_0';
DELETE FROM `Format` where `code` = 'I_BK_300_4010_V_1_0_MIG';
DELETE FROM `Format` where `code` = 'I_BK_300_5030_V_2_0_MIG';
DELETE FROM `Format` where `code` = 'I_BK_301_4010_N1';
DELETE FROM `Format` where `code` = 'I_BK_301_4010_NYKS';
DELETE FROM `Format` where `code` = 'I_BK_301_4010_V_1_0';
DELETE FROM `Format` where `code` = 'I_BK_IFTMBC_D99B_MEAU';
DELETE FROM `Format` where `code` = 'I_BK_IFTMBC_D99B_MIG';
DELETE FROM `Format` where `code` = 'I_BK_IFTMBC_D99B_N1';
DELETE FROM `Format` where `code` = 'I_BK_IFTMBF_D99B_N1';
DELETE FROM `Format` where `code` = 'I_BK_IFTMBF_D99B_SMBN';
DELETE FROM `Format` where `code` = 'I_BK_IFTMBF_D99B_V_1_0';
DELETE FROM `Format` where `code` = 'I_BK_IFTMIN_D99B_V_1_0';
DELETE FROM `Format` where `code` = 'I_SI_304_4010_DUPONT';
DELETE FROM `Format` where `code` = 'I_SI_304_4010_ECS';
DELETE FROM `Format` where `code` = 'I_SI_304_4010_OCS';
DELETE FROM `Format` where `code` = 'I_SI_304_4010_V_1_0';
DELETE FROM `Format` where `code` = 'I_SI_FLAT_V_1_0';
DELETE FROM `Format` where `code` = 'I_SI_IFTMIN_D99B_SANSF';
DELETE FROM `Format` where `code` = 'I_SI_IFTMIN_D99B_V_1_0';
DELETE FROM `Format` where `code` = 'I_SI_XML_FMS_N1';
DELETE FROM `Format` where `code` = 'I_SI_XML_V_1_0';
DELETE FROM `Format` where `code` = 'I_TT_315_4010_V_1_0';
DELETE FROM `Format` where `code` = 'I_UN_997_4010_V_1_0';
DELETE FROM `Format` where `code` = 'IFTMBF2_D99B_IN_V20_NVO';
DELETE FROM `Format` where `code` = 'IFTMBF2_D99B_OUT_COSCO';
DELETE FROM `Format` where `code` = 'IFTMBF2_D99B_OUT_KLINE';
DELETE FROM `Format` where `code` = 'IFTMBFS_D99B_OUT_UASC_V20';
DELETE FROM `Format` where `code` = 'IFTMBFS_D99B_OUT_V20';
DELETE FROM `Format` where `code` = 'IFTMCS_D99B_XML_IN';
DELETE FROM `Format` where `code` = 'IFTMCS_D99B_XML_OUT';
DELETE FROM `Format` where `code` = 'IFTMIN_D99B_IN_ASIATRADE';
DELETE FROM `Format` where `code` = 'IFTMIN_D99B_IN_PANALPINA';
DELETE FROM `Format` where `code` = 'IFTMIN_D99B_IN_VGM';
DELETE FROM `Format` where `code` = 'IFTMIN_D99B_OUT_SI3';
DELETE FROM `Format` where `code` = 'IFTMINS_D99B_IN';
DELETE FROM `Format` where `code` = 'IFTMINS_D99B_IN_KN_V20';
DELETE FROM `Format` where `code` = 'IFTMINS_D99B_IN_PANA_V20';
DELETE FROM `Format` where `code` = 'IFTMINS_D99B_IN_V20';
DELETE FROM `Format` where `code` = 'IFTMINS_D99B_OUT';
DELETE FROM `Format` where `code` = 'IFTMINS_D99B_OUT_MOLU_V20';
DELETE FROM `Format` where `code` = 'IFTMINS_D99B_OUT_V20';
DELETE FROM `Format` where `code` = 'IFTMINS_FF_OUT';
DELETE FROM `Format` where `code` = 'IFTSAI_CSV_OUT_OCS';
DELETE FROM `Format` where `code` = 'IFTSAI_D99B_OUT_AGILITY';
DELETE FROM `Format` where `code` = 'IFTSAI_D99B_OUT_KN';
DELETE FROM `Format` where `code` = 'O_BK_2_0_ERROR';
DELETE FROM `Format` where `code` = 'O_BK_2_0_SUCCESS';
DELETE FROM `Format` where `code` = 'O_BK_300_4010_NYK';
DELETE FROM `Format` where `code` = 'O_BK_300_4010_V_1_0';
DELETE FROM `Format` where `code` = 'O_BK_300_4010_ZIM';
DELETE FROM `Format` where `code` = 'O_BK_301_004010_V_2_0_EXP';
DELETE FROM `Format` where `code` = 'O_BK_301_4010_ALLI';
DELETE FROM `Format` where `code` = 'O_BK_301_4010_DUPONT';
DELETE FROM `Format` where `code` = 'O_BK_301_4010_PHILI';
DELETE FROM `Format` where `code` = 'O_BK_301_4010_V_1_0';
DELETE FROM `Format` where `code` = 'O_BK_301_4010_V_1_0_MIG_ALIAS_N1';
DELETE FROM `Format` where `code` = 'O_BK_301_4010_V_1_0_MIG_N1';
DELETE FROM `Format` where `code` = 'O_BK_FLAT_V_1_0';
DELETE FROM `Format` where `code` = 'O_BK_FLAT_V_1_0_MIG';
DELETE FROM `Format` where `code` = 'O_BK_FLAT_V_1_0_MIG_TRANS';
DELETE FROM `Format` where `code` = 'O_BK_IFTMBC_D99B_KN';
DELETE FROM `Format` where `code` = 'O_BK_XML_V_1_0';
DELETE FROM `Format` where `code` = 'O_BR_XML_V_2_0_ACKANS';
DELETE FROM `Format` where `code` = 'O_SI_304_4010_ACT';
DELETE FROM `Format` where `code` = 'O_SI_304_4010_N1';
DELETE FROM `Format` where `code` = 'O_SI_304_4010_V_1_0';
DELETE FROM `Format` where `code` = 'O_SI_IFTMIN_D99B_ACT';
DELETE FROM `Format` where `code` = 'O_SI_IFTMIN_D99B_N1';
DELETE FROM `Format` where `code` = 'O_SI_IFTMIN_D99B_V_1_0';
DELETE FROM `Format` where `code` = 'O_TT_315_4010_DUPONT';
DELETE FROM `Format` where `code` = 'O_TT_FLAT_TRANS';
DELETE FROM `Format` where `code` = 'O_TT_FLAT_V_1_0';
DELETE FROM `Format` where `code` = 'O_TT_IFTSTA_D99B_V_1_0';
DELETE FROM `Format` where `code` = 'O_UN_990_4010_V_1_0';
DELETE FROM `Format` where `code` = 'O_UN_990_4010_V_2_0';
DELETE FROM `Format` where `code` = 'O_UN_APERAK_D99B_V_1_0';
DELETE FROM `Format` where `code` = 'O_UN_XML_V_1_0';
DELETE FROM `Format` where `code` = 'SI_XML_IN_JBS';
DELETE FROM `Format` where `code` = 'SI_XML_IN_SI3';
DELETE FROM `Format` where `code` = 'SI_XML_IN_VGM';
DELETE FROM `Format` where `code` = 'STATUS_XML_OUT_AGILITY';
DELETE FROM `Format` where `code` = 'STATUS_XML_OUT_OCS';

-- Adjust module code for messageFA context. Remove inactive context codes

UPDATE `Context` set `moduleCode` = 'network', `lastModifiedDate` = '2018-04-15 12:00:00' where `code` = 'messageFA';

DELETE FROM `Context` where `code` = 'publishBL';
DELETE FROM `Context` where `code` = 'acceptBookingRequest';
DELETE FROM `Context` where `code` = 'externalBKError';
DELETE FROM `Context` where `code` = 'externalBKSuccess';
DELETE FROM `Context` where `code` = 'reportBKRR';
DELETE FROM `Context` where `code` = 'acceptInvD';
DELETE FROM `Context` where `code` = 'acceptInvP';
DELETE FROM `Context` where `code` = 'acceptInvR';
DELETE FROM `Context` where `code` = 'functionalAccept';
DELETE FROM `Context` where `code` = 'functionalAck';
DELETE FROM `Context` where `code` = 'submitSI';

-- Remove inactive module codes

DELETE FROM `Module` where `code` = 'BillOfLading';
DELETE FROM `Module` where `code` = 'eInvoice';
DELETE FROM `Module` where `code` = 'Pipeline';
DELETE FROM `Module` where `code` = 'ShippingInstruction';

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
