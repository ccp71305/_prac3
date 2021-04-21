/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
/*Table structure for table `ontainerEvent.OutboundThreshold` */

use ContainerEvent;
DROP TABLE IF EXISTS ContainerEvent.OutboundThreshold;
CREATE TABLE ContainerEvent.OutboundThreshold
(
	integrationProfileFormatId int not null,
	transactionCount int not null,
	lastExecutionDatetime bigint not null,
	lastTransactionCreationDatetime bigint not null,
	locked tinyint not null,
    transactionsPerFile int not null,
    timeLimitInMinutes int not null,
	constraint OutboundThreshold_pk
		primary key (integrationProfileFormatId)
);


/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
