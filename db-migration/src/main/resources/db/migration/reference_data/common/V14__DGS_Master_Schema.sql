/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
/*Table structure for table `DangerousGoods` */

DROP TABLE IF EXISTS `DangerousGoods`;

create table `DangerousGoods`
(
    Id                         int auto_increment primary key,
    imdgVersion                varchar(8) not null comment 'Version of IMDG Regulation Reference',
    undgNumber                 varchar(4) not null comment 'Four digit number that is assigned to dangerous, hazardous and harmful substances by United Nations',
    variantCode                varchar(2) null,
    variant                    varchar(6) null comment '4 character code describing the variant',
    variation                  varchar(512) null,
    imoClass1                  varchar(36) null comment 'Class assigned to the substance',
    imoClass2                  varchar(36) null comment 'Class Number of any subsidiary hazards which has been identified by applying the classification system',
    imoClass3                  varchar(36) null comment 'Class Number of any subsidiary hazards which has been identified by applying the classification system',
    properShippingName         varchar(1024) null comment 'Name that accurately describes the goods in the Dangerous Good List',
    packingGroup               varchar(4) null comment 'Packing Group Number assigned to substance or article',
    emsNumber                  varchar(12) null comment 'Refers to relevant emergency schedules for FIRE and SPILLAGE in the EMS Guid',
    marinePollutant            varchar(6) null comment 'If the goods belong to the classification of Marine Pollutant',
    flashpoint                 varchar(30) null,
    flashpointStartTemperature varchar(30) null comment 'Lowest temperature of a liquid at which its vapour form an ignitable mixture with air',
    flashpointEndTemperature   varchar(30) null comment 'Lowest temperature of a liquid at which its vapour form an ignitable mixture with air',
    flashpointTemperatureUOM   varchar(4) null comment 'UOM for Flashpoint temperature',
    limitedQuantity            varchar(30) null comment 'To indicate if the quantity per inner and outer packing for transporting dangerous good as maximum quantity as limited quantity in accordance to Chapter 3.4',
    limitedQuantityUOM         varchar(4) null comment 'UOM for limited quantity',
    exceptedQuantity           varchar(24) null comment 'Alpha-numeric code for indicating the maximum quantity per inner and outer packing for transporting dangerous good as excepted quantities as per Chapter 3.5',
    technicalName              varchar(1024) null comment 'Alternate for PSN. PSN supplemented with their technical or chemical group names as described in 3.1.2.8 IMDG Code. Also used for Technical Name for Reportable Quantity',
    technicalNameRequired      varchar(12) null,
    treatAs                    varchar(512) null,
    dglPhrase                  varchar(512) null,
    stow                       varchar(36) null,
    stowCategory               varchar(36) null,
    segregationGroup           varchar(512) null comment 'Grouping of Dangerous Goods having certain similar chemical properties',
    specialProvision           varchar(512) null,
    packingInstruction         varchar(512) null,
    packingProvision           varchar(512) null,
    ibcInstruction             varchar(512) null,
    ibcProvision               varchar(512) null,
    tankInstruction            varchar(512) null,
    tankProvision              varchar(512) null,
    createdDate                datetime default CURRENT_TIMESTAMP null,
    createdBy                  varchar(35) null,
    lastModifiedDate           datetime default CURRENT_TIMESTAMP null,
    lastModifiedBy             varchar(35) null,
    KEY                        undgNumber (undgNumber)
) ENGINE = InnoDB DEFAULT CHARACTER SET = utf8 AUTO_INCREMENT = 1;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
